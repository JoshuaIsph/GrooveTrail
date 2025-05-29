package at.qe.skeleton.controllers;


import at.qe.skeleton.model.PlayType;
import at.qe.skeleton.services.playback.PlaybackService;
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

    @PostMapping("/start/{playlistId}/cluster/{id}")
    public ResponseEntity<Void> startClusterPlayback(@PathVariable Long id,
                                                     @PathVariable Long playlistId){
        playbackService.startPlayback(PlayType.CLUSTER, id, playlistId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/start/{playlistId}/net/{id}")
    public ResponseEntity<Void> startNetPlayback(@PathVariable Long id,
                                                 @PathVariable Long playlistId) {
        playbackService.startPlayback(PlayType.NET, id, playlistId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/stop/cluster/{id}")
    public ResponseEntity<Void> stopClusterPlayback(@PathVariable Long id) {
        playbackService.stopPlayback(PlayType.CLUSTER, id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/stop/net/{id}")
    public ResponseEntity<Void> stopNetPlayback(@PathVariable Long id) {
        playbackService.stopPlayback(PlayType.NET, id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/skip/cluster/{id}")
    public ResponseEntity<Void> skipClusterPlayback(@PathVariable Long id) {
        playbackService.skipPlayback(PlayType.CLUSTER, id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/skip/net/{id}")
    public ResponseEntity<Void> skipNetPlayback(@PathVariable Long id) {
        playbackService.skipPlayback(PlayType.NET, id);
        return ResponseEntity.ok().build();
    }



}
