package at.qe.skeleton.services;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SseKeepAliveTask {
    private final SseService sseService;

    public SseKeepAliveTask(SseService sseService) {
        this.sseService = sseService;
    }

    @Scheduled(fixedRate = 30000)
    public void sendKeepAliveToAll() {
        sseService.sendKeepAlive();
    }
}
