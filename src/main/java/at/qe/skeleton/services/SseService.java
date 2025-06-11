package at.qe.skeleton.services;

import at.qe.skeleton.mappers.NotificationMapper;
import at.qe.skeleton.model.Notification;
import at.qe.skeleton.model.Userx;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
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
    public SseEmitter subscribe() {
        Userx user = userxService.getAuthenticatedUser();
        String userId = user.getId().toString();

        logger.info("New SSE subscription for user ID: {}", userId);

        SseEmitter emitter = new SseEmitter(0L);
        emitters.put(userId, emitter);

        emitter.onCompletion(() -> {
            emitters.remove(userId);
            logger.info("SSE connection completed for user ID: {}", userId);
        });
        emitter.onTimeout(() -> {
            emitters.remove(userId);
            logger.warn("SSE connection timed out for user ID: {}", userId);
        });
        emitter.onError((e) -> {
            emitters.remove(userId);
            logger.error("SSE error for user ID: {}", userId, e);
        });

        try {
            emitter.send(SseEmitter.event().name("init").data("connected"));
            logger.debug("Sent init event to user ID: {}", userId);
        } catch (IOException e) {
            logger.error("Failed to send init event to user ID: {}", userId, e);
            emitter.completeWithError(e);
        }

        return emitter;
    }


    /**
     * Send notification via SSE to the frontend
     *
     * @param notification the notification to send
     * @return if sending succeeded
     */
    public boolean send(Notification notification) {
        String userIdStr = notification.getRecipient().getId().toString();
        SseEmitter emitter = emitters.get(userIdStr);

        logger.debug("Trying to send notification to user ID: {}", userIdStr);
        logger.debug("Current SSE emitter keys: {}", emitters.keySet());


        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event()
                        .name("notification")
                        .data(notificationMapper.mapTo(notification)));
                logger.info("Sent notification to user ID: {}", userIdStr);
                return true;
            } catch (IOException | IllegalStateException e) {
                logger.error("Failed to send notification to user ID: {}", userIdStr, e);
                emitter.completeWithError(e);
                emitters.remove(userIdStr);
            }
        }
        return false;
    }

    @PreDestroy
    public void onShutdown() {
        for (SseEmitter emitter : emitters.values()) {
            emitter.complete();
        }
        emitters.clear();
        logger.info("Closed all SSE emitters during shutdown");
    }

}

