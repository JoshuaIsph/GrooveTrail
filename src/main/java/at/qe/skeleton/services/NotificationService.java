package at.qe.skeleton.services;

import at.qe.skeleton.dtos.sse.PlaybackStateDTO;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.mappers.NotificationMapper;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.Validator;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Collection;
import java.util.List;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);
    private final RestTemplate restTemplate;
    private final NotificationRepository notificationRepository;
    private final SseService sseService;
    private final UserxService userxService;
    private final NotificationMapper notificationMapper;

    @Autowired
    public NotificationService(RestTemplate restTemplate, NotificationRepository notificationRepository, SseService sseService, UserxService userxService, NotificationMapper notificationMapper) {
        this.restTemplate = restTemplate;
        this.notificationRepository = notificationRepository;
        this.sseService = sseService;
        this.userxService = userxService;
        this.notificationMapper = notificationMapper;
    }

    /**
     * Get the notifications by recipient id
     *
     * @return a list of notifications to the recipient
     */
    public List<Notification> getNotificationsOfAuthenticatedUser() {
        Userx current = userxService.getAuthenticatedUser();
        return notificationRepository.findAllByRecipientId(current.getId());
    }

    /**
     * Get a notification by id
     * @param id the notification id
     * @return the notification
     */
    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Notification with id " + id + " not found"));
    }

    /**
     * Toggle the read boolean of a notification by id
     * @param id the id of the notification
     * @return the updated notification
     */
    public Notification toggleNotificationReadById(Long id) {
        Notification notification = getNotificationById(id);
        notification.setRead(!notification.isRead());
        return saveNotification(notification);
    }

    public void sendPlaybackState(
            PlaybackActionType playbackActionType,
            PlayType playType,
            Long targetId,
            Collection<Userx> recipients
    ) {
        runAfterCommit(() -> sendPlaybackStateAfterCommit(playbackActionType, playType, targetId, recipients));
    }

    public void sendPlaybackStateAfterCommit(
            PlaybackActionType playbackActionType,
            PlayType playType,
            Long targetId,
            Collection<Userx> recipients
    ) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }
        Userx actuator = userxService.getAuthenticatedUser();
        for (Userx recipient : recipients) {
            if (!recipient.getId().equals(actuator.getId())) {
                sseService.send(
                        recipient.getUsername(),
                        SSEMessageType.PLAYBACK_STATE.toString(),
                        new PlaybackStateDTO(playbackActionType, playType, targetId));
            }
        }
    }

    /**
     * send notifications to multiple recipients via sse
     * @param content the actual message content
     * @param recipients the recipients to send the notification to
     * @param refetchEntityType the entity type for the frontend to know what to refetch
     * @param refetchEntityId the entity id for the frontend to know which entity to refetch
     * @param refetchActionType the action
     */
    public void sendNotification(
            String content,
            Collection<Userx> recipients,
            RefetchEntityType refetchEntityType,
            Long refetchEntityId,
            RefetchActionType refetchActionType
    ) {
        runAfterCommit(() -> sendNotificationAfterCommit(content, recipients, refetchEntityType, refetchEntityId, refetchActionType));
    }

    /**
     * send notifications to multiple recipients via sse
     * @param content the actual message content
     * @param recipients the recipients to send the notification to
     * @param refetchEntityType the entity type for the frontend to know what to refetch
     * @param refetchEntityId the entity id for the frontend to know which entity to refetch
     * @param refetchActionType the action
     */
    public void sendNotificationAfterCommit(
            String content,
            Collection<Userx> recipients,
            RefetchEntityType refetchEntityType,
            Long refetchEntityId,
            RefetchActionType refetchActionType
    ) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }
        Userx actuator = userxService.getAuthenticatedUser();
        for (Userx recipient : recipients) {
            if (!recipient.getId().equals(actuator.getId())) {
                Notification notification = buildNotification(content, actuator, recipient, refetchEntityType, refetchEntityId, refetchActionType);
                boolean success = sseService.send(
                        recipient.getUsername(),
                        SSEMessageType.NOTIFICATION.toString(),
                        notificationMapper.mapTo(notification));
                if (success) {
                    // if sent successfully to the frontend, the notification is already read through the popup
                    toggleNotificationReadById(notification.getId());
                }
            }
        }
    }

    /**
     * build a new notification
     * @param content the actual message content
     * @param recipient the recipient to receive the notification
     * @param refetchEntityType the entity type for the frontend to know what to refetch
     * @param refetchEntityId the entity id for the frontend to know which entity to refetch
     * @param refetchActionType the action
     */
    public Notification buildNotification(String content, Userx actuator, Userx recipient, RefetchEntityType refetchEntityType, Long refetchEntityId, RefetchActionType refetchActionType) {
        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setContent(actuator.getUsername() + " " + content);
        notification.setTimestamp(Timestamp.from(Instant.now()));
        notification.setRefetchEntityType(refetchEntityType);
        notification.setRefetchEntityId(refetchEntityId);
        notification.setRefetchActionType(refetchActionType);
        return saveNotification(notification);
    }

    /**
     * Save a new notification
     *
     * @param notification the notification to save
     * @return the saved notification
     */
    public Notification saveNotification(Notification notification) {
        validateNotification(notification);
        return notificationRepository.save(notification);
    }

    /**
     * Delete a notification
     * @param id the id of the notification to delete
     */
    public void deleteNotification(Long id) {
        Notification notification = getNotificationById(id);
        notificationRepository.delete(notification);
    }

    /**
     * Post to Raspberry API
     *
     * @param method
     * @param endpoint the raspberry API endpoint
     * @param body     the body of the POST request
     */
    // todo: public or private? (usage in playbakcService)
    // added try catch statement to prevent other methods from throwing errors.
    // Logging should be added as soon as available.
    public void callRaspberry(HttpMethod method, String endpoint, Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Object> requestEntity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    endpoint,
                    HttpMethod.POST,
                    requestEntity,
                    String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                logger.warn("POST to Raspberry failed: status={}, endpoint={}", response.getStatusCode(), endpoint);
            } else {
                logger.info("POST to Raspberry succeeded: status={}, endpoint={}", response.getStatusCode(), endpoint);
            }

        } catch (ResourceAccessException e) {
            logger.warn("Raspberry not reachable at {}: {}", endpoint, e.getMessage());
        } catch (HttpClientErrorException e) {
            logger.warn("Raspberry responded with error {}: {}", e.getStatusCode(), endpoint);
        } catch (Exception e) {
            logger.warn("Unexpected error during POST to Raspberry {}: {}", endpoint, e.getMessage(), e);
        }
    }

    /**
     * Notify Raspberries that are affected by playlist changes
     *
     * @param playlistId the playlist ID
     * @param endpoint   the endpoint of the raspberry API to post to
     * @param clusters
     */
    public void notifyPlaylistChange(Long playlistId, String endpoint, List<Cluster> clusters) {
        runAfterCommit(() -> notifyPlaylistChangeAfterCommit(playlistId, endpoint, clusters));
    }

    private void notifyPlaylistChangeAfterCommit(Long playlistId, String endpoint, List<Cluster> clusters) {
        if (clusters == null || clusters.isEmpty()) {
            return;
        }
        clusters.stream()
                .flatMap(cluster -> cluster.getRaspberries().stream())
                .distinct()
                .forEach(raspberry -> {
                    String targetUrl = String.format("http://%s/playlist/%d%s",
                            raspberry.getAddress() + ":8000", playlistId, endpoint);
                    callRaspberry(HttpMethod.POST, targetUrl, null);
                });
    }

    public void notifyCluster(List<Cluster> clusters) {
        runAfterCommit(() -> notifyClusterAfterCommit(clusters));
    }

    public void notifyClusterAfterCommit(List<Cluster> clusters) {
        if (clusters == null || clusters.isEmpty()) {
            return;
        }
        clusters.stream()
                .flatMap(cluster -> cluster.getRaspberries().stream())
                .distinct()
                .forEach(raspberry -> {
                    String targetUrl = "http://" + raspberry.getAddress() + ":8000/update-cluster";
                    callRaspberry(HttpMethod.POST, targetUrl, null);
                });
    }

    private void runAfterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run(); // no active transaction, run immediately
        }
    }

    /**
     * Validate a notification
     *
     * @param notification the notification to validate
     */
    private void validateNotification(Notification notification) {
        validateCondition(notification != null, "Notification is null");
        validateCondition(notification.getRecipient() != null, "Recipient is null");
        validateCondition(notification.getTimestamp() != null, "Timestamp is null");
        validateCondition(notification.getContent() != null, "Content is null");
    }

    /**
     * Validate a condition
     *
     * @param condition the condition to validate
     * @param message   the error message to throw if the condition is not met
     */
    private void validateCondition(boolean condition, String message) {
        if (!condition) {
            throw new InvalidEntityException(message);
        }
    }
}
