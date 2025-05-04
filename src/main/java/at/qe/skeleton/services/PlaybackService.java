package at.qe.skeleton.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ScheduledFuture;

@Service
public class PlaybackService {
    private final PlaylistService playlistService;
    private final RaspberryService raspberryService;
    private final TaskScheduler taskScheduler;

    private final Map<Long, ScheduledFuture<?>> activeTimeouts = new HashMap<>();
    private Duration timeoutDuration = Duration.ofSeconds(120); // Default timeout duration

    @Autowired
    public PlaybackService(PlaylistService playlistService, RaspberryService raspberryService, TaskScheduler taskScheduler) {
        this.playlistService = playlistService;
        this.raspberryService = raspberryService;

        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(5);
        scheduler.initialize();
        this.taskScheduler = scheduler;
    }

    public void stopPlayback(Long raspberryId) {
        // Cancel any existing timeout for this Raspberry Pi
        cancelTimeout(raspberryId);
    }

    public void startPlaybackWithTimeout(Long raspberryId, Long playlistId) {
        // Cancel any existing timeout first
        cancelTimeout(raspberryId);

        // Schedule a new timeout
        ScheduledFuture<?> future = taskScheduler.schedule(
                () -> stopPlayback(raspberryId),
                Instant.now().plus(timeoutDuration)
        );

        // Store the timeout
        activeTimeouts.put(raspberryId, future);
    }

    public void handleMotionDetection(Long raspberryId) {
        // Reset the timeout by canceling existing one
        cancelTimeout(raspberryId);

        // Create a new timeout
        ScheduledFuture<?> future = taskScheduler.schedule(
                () -> stopPlayback(raspberryId),
                Instant.now().plus(timeoutDuration)
        );

        // Store the new timeout
        activeTimeouts.put(raspberryId, future);
    }

    public void cancelTimeout(Long raspberryId) {
        ScheduledFuture<?> future = activeTimeouts.get(raspberryId);
        if (future != null) {
            future.cancel(false);
            activeTimeouts.remove(raspberryId);
        }
    }

    public void setTimeoutDuration(Duration duration) {
        this.timeoutDuration = duration;
    }

    public Duration getTimeoutDuration() {
        return timeoutDuration;
    }


}
