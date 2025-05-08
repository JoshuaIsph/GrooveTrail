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
    private final PlaybackService playbackService;

    @Autowired
    public PlaybackController(PlaybackService playbackService) {
        this.playbackService = playbackService;
    }

    @GetMapping("/motion-detected")
    public ResponseEntity<String> motionDetected(@RequestParam Long roomId) {
        playbackService.handleMotionDetection(roomId);
        return ResponseEntity.ok("Motion detected and timeout reset");
    }

    @PostMapping("/timeout")
    public ResponseEntity<String> setTimeoutDuration(@RequestParam long seconds) {
        Duration duration = Duration.ofSeconds(seconds);
        playbackService.setTimeoutDuration(duration);
        return ResponseEntity.ok("Timeout duration set to " + seconds + " seconds");
    }

    //todo: enum for flag
    @PostMapping("/start")
    public ResponseEntity<String> startPlayback(@RequestParam Long roomId) {
        playbackService.startPlaybackWithTimeout(roomId, true);
        return ResponseEntity.ok("Playback started for room: " + roomId);
    }

    @PostMapping("/stop")
    public ResponseEntity<String> stopPlayback(@RequestParam Long roomId) {
        playbackService.stopPlayback(roomId);
        return ResponseEntity.ok("Playback stopped for Room: " + roomId);
    }

    @GetMapping("/timeout")
    public ResponseEntity<Long> getTimeoutDuration() {
        return ResponseEntity.ok(playbackService.getTimeoutDuration().getSeconds());
    }


}
