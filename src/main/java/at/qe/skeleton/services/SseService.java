package at.qe.skeleton.services;

import at.qe.skeleton.mappers.NotificationMapper;
import at.qe.skeleton.model.Notification;
import at.qe.skeleton.model.Userx;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SseService {

    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();
    private final UserxService userxService;
    private final NotificationMapper notificationMapper;

    public SseService(UserxService userxService, NotificationMapper notificationMapper) {
        this.userxService = userxService;
        this.notificationMapper = notificationMapper;
    }

    public SseEmitter subscribe() {
        Userx user = userxService.getAuthenticatedUser();
        String userId = user.getId().toString();
        SseEmitter emitter = new SseEmitter(0L);
        emitters.put(userId, emitter);

        emitter.onCompletion(() -> emitters.remove(userId));
        emitter.onTimeout(() -> emitters.remove(userId));
        emitter.onError((e) -> emitters.remove(userId));

        try {
            emitter.send(SseEmitter.event().name("init").data("connected"));
        } catch (IOException e) {
            emitter.completeWithError(e);
        }

        return emitter;
    }

    public void send(Notification notification) {
        String userIdStr = notification.getRecipient().getId().toString();
        SseEmitter emitter = emitters.get(userIdStr);
        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event().name("notification").data(notificationMapper.mapTo(notification)));
            } catch (IOException | IllegalStateException e) {
                emitter.completeWithError(e);
                emitters.remove(userIdStr);
            }
        }
    }
}

