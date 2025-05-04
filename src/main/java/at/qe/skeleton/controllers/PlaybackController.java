package at.qe.skeleton.controllers;


import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.PlaybackService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.RaspberryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/playback")
public class PlaybackController {
    private final ClusterService clusterService;
    private final PlaylistService playlistService;
    private final RaspberryService raspberryService;
    private final PlaybackService playbackService;

    @Autowired
    public PlaybackController(ClusterService clusterService, PlaylistService playlistService,
            RaspberryService raspberryService, PlaybackService playbackService) {
        this.clusterService = clusterService;
        this.playlistService = playlistService;
        this.raspberryService = raspberryService;
        this.playbackService = playbackService;
    }

    @GetMapping("/motion-detected")
    public ResponseEntity<String> motionDetected(@RequestParam Long raspberryId) {
        playbackService.handleMotionDetection(raspberryId);
        return ResponseEntity.ok("Motion detected and timeout reset");
    }

    @PostMapping("/timeout")
    public ResponseEntity<String> setTimeoutDuration(@RequestParam long seconds) {
        Duration duration = Duration.ofSeconds(seconds);
        playbackService.setTimeoutDuration(duration);
        return ResponseEntity.ok("Timeout duration set to " + seconds + " seconds");
    }

    @PostMapping("/start")
    public ResponseEntity<String> startPlayback(@RequestParam Long raspberryId, @RequestParam Long playlistId) {
        playbackService.startPlaybackWithTimeout(raspberryId, playlistId);
        return ResponseEntity.ok("Playback started for Raspberry Pi: " + raspberryId);
    }

    @PostMapping("/stop")
    public ResponseEntity<String> stopPlayback(@RequestParam Long raspberryId) {
        playbackService.stopPlayback(raspberryId);
        return ResponseEntity.ok("Playback stopped for Raspberry Pi: " + raspberryId);
    }

    @GetMapping("/timeout")
    public ResponseEntity<Long> getTimeoutDuration() {
        return ResponseEntity.ok(playbackService.getTimeoutDuration().getSeconds());
    }

    //todo is this needed?
    @PostMapping("/skip")
    public void skipPlayback(Long clusterId, Long userId) {
        // Logic to skip playback
    }

}
