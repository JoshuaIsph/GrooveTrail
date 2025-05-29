package at.qe.skeleton.controllers;


import at.qe.skeleton.services.PlaybackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

@RestController
@RequestMapping("/api/playback")
public class PlaybackController {
    private static final Logger logger = LoggerFactory.getLogger(PlaybackController.class);
    private final PlaybackService playbackService;

    @Autowired
    public PlaybackController(PlaybackService playbackService) {
        this.playbackService = playbackService;
    }

    @GetMapping("/motion-detected")
    public ResponseEntity<String> motionDetected(@RequestParam Long roomId) {
        logger.info("GET Motion detected in room: {}", roomId);
        playbackService.handleMotionDetection(roomId);
        logger.debug("Motion detection handled for room: {}", roomId);
        return ResponseEntity.ok("Motion detected and timeout reset");
    }

    @PostMapping("/timeout")
    public ResponseEntity<String> setTimeoutDuration(@RequestParam long seconds) {
        logger.info("POST Setting timeout duration to {} seconds", seconds);
        Duration duration = Duration.ofSeconds(seconds);
        playbackService.setTimeoutDuration(duration);
        logger.debug("Timeout duration set to {} seconds", seconds);
        return ResponseEntity.ok("Timeout duration set to " + seconds + " seconds");
    }

    @PostMapping("/start")
    public ResponseEntity<String> startPlayback(@RequestParam Long roomId) {
        logger.info("POST Starting playback for room: {}", roomId);
        playbackService.startPlaybackWithTimeout(roomId, true);
        logger.debug("Playback started for room: {}", roomId);
        return ResponseEntity.ok("Playback started for room: " + roomId);
    }

    @PostMapping("/stop")
    public ResponseEntity<String> stopPlayback(@RequestParam Long roomId) {
        logger.info("POST Stopping playback for room: {}", roomId);
        playbackService.stopPlayback(roomId);
        logger.debug("Playback stopped for room: {}", roomId);
        return ResponseEntity.ok("Playback stopped for Room: " + roomId);
    }

    @GetMapping("/timeout")
    public ResponseEntity<Long> getTimeoutDuration() {
        logger.info("GET Current timeout duration");
        return ResponseEntity.ok(playbackService.getTimeoutDuration().getSeconds());
    }


}
