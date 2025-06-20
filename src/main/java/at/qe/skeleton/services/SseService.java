package at.qe.skeleton.services;

import at.qe.skeleton.dtos.sse.SSEMessageDTO;
import at.qe.skeleton.mappers.NotificationMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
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

    public boolean isAlreadySubscribed(String username) {
        return emitters.containsKey(username);
    }

    /**
     * Subscribe to SSE
     *
     * @return the emitter
     */
    public SseEmitter subscribe(String username) {
        if (emitters.containsKey(username)) {
            logger.warn("User {} already has a connection. Terminating old emitter.", username);
            emitters.get(username).complete();
            emitters.remove(username);
        }

        logger.info("New SSE subscription for user: {}", username);

        SseEmitter emitter = new SseEmitter(0L);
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
     * @param message the message to send
     * @return if sending succeeded
     */
    public boolean send(String username, String type, Object data) {
        SseEmitter emitter = emitters.get(username);

        logger.debug("Trying to send notification with type {} to user: {} --- available: {}", type, username, emitters.keySet());

        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event()
                        .name(type)
                        .data(data));
                logger.info("\tSent notification to user: {}", username);
                return true;
            } catch (Exception e) {
                logger.error("\tFailed to send notification to user: {}", username, e);
                emitter.completeWithError(e);
                emitters.remove(username);
            }
        }
        return false;
    }

    public void sendKeepAlive() {
        for (Map.Entry<String, SseEmitter> entry : emitters.entrySet()) {
            String username = entry.getKey();
            SseEmitter emitter = entry.getValue();
            try {
                emitter.send(SseEmitter.event().name("keep-alive").data("ping"));
                logger.debug("Sent keep-alive to user: {}", username);
            } catch (Exception e) {
                logger.warn("Failed to send keep-alive to user: {}", username, e);
                emitter.completeWithError(e);
                emitters.remove(username);
            }
        }
    }

}

