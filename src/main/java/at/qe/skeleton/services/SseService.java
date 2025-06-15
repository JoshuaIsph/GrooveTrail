package at.qe.skeleton.services;

import at.qe.skeleton.mappers.NotificationMapper;
import at.qe.skeleton.model.Notification;
import at.qe.skeleton.model.Userx;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SseService {
    private static final Logger logger = LoggerFactory.getLogger(SseService.class);
    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();
    private final UserxService userxService;
    private final NotificationMapper notificationMapper;

    public SseService(UserxService userxService, NotificationMapper notificationMapper) {
        this.userxService = userxService;
        this.notificationMapper = notificationMapper;
    }

    /**
     * Subscribe to SSE
     *
     * @return the emitter
     */
    public SseEmitter subscribe(String username) {
        if (emitters.containsKey(username)) {
            logger.info("User {} is already subscribed to SSE.", username);
            SseEmitter emitter = emitters.get(username);
            return emitters.get(username);
        }

        logger.info("New SSE subscription for user: {}", username);

        SseEmitter emitter = new SseEmitter(Duration.ofSeconds(60L).toMillis());
        emitters.put(username, emitter);

        emitter.onCompletion(() -> {
            emitters.remove(username);
            logger.info("SSE connection completed for user: {}", username);
        });
        emitter.onTimeout(() -> {
            emitter.complete();
            logger.warn("SSE connection timed out for user: {}", username);
        });
        emitter.onError((e) -> {
            if (e instanceof AsyncRequestTimeoutException) {
                logger.warn("SSE timeout (AsyncRequestTimeoutException) for user: {}", username);
            } else {
                logger.error("SSE error for user: {}", username, e);
            }
            emitter.complete();
            logger.error("SSE error for user: {}", username, e);
        });

        try {
            emitter.send(SseEmitter.event().name("init").data("connected"));
            logger.debug("Sent init event to user: {}", username);
        } catch (IOException e) {
            emitter.complete();
            logger.error("Failed to send init event to user: {}", username, e);

        }

        return emitter;
    }

    public void unsubscribe(String username) {
        logger.info("Unsubscribe from SSE for user: {}", username);
        SseEmitter emitter = emitters.remove(username);
        if (emitter != null) {
            emitter.complete();
        } else {
            logger.warn("No SSE connection found for user: {}", username);
        }
    }


    /**
     * Send notification via SSE to the frontend
     *
     * @param notification the notification to send
     * @return if sending succeeded
     */
    public boolean send(Notification notification) {
        String username = notification.getRecipient().getUsername();
        SseEmitter emitter = emitters.get(username);

        logger.debug("Trying to send notification to user ID: {}", username);
        logger.debug("Current SSE emitter keys: {}", emitters.keySet());


        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event()
                        .name("notification")
                        .data(notificationMapper.mapTo(notification)));
                logger.info("Sent notification to user ID: {}", username);
                return true;
            } catch (IOException | IllegalStateException e) {
                logger.error("Failed to send notification to user ID: {}", username, e);
                emitter.completeWithError(e);
                emitters.remove(username);
            }
        }
        return false;
    }
}

