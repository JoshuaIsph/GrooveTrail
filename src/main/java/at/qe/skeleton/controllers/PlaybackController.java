package at.qe.skeleton.controllers;


import at.qe.skeleton.model.PlayType;
import at.qe.skeleton.services.playback.PlaybackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Controller for handling playback operations.
 * Provides endpoints to start, stop, and skip playback for clusters and networks.
 */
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
        logger.info("Starting cluster playback for ID: {}, Playlist ID: {}", id, playlistId);
        playbackService.startPlayback(PlayType.CLUSTER, id, playlistId);
        logger.debug("Cluster playback started for ID: {}, Playlist ID: {}", id, playlistId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/start/{playlistId}/net/{id}")
    public ResponseEntity<Void> startNetPlayback(@PathVariable Long id,
                                                 @PathVariable Long playlistId) {
        logger.info("Starting net playback for ID: {}, Playlist ID: {}", id, playlistId);
        playbackService.startPlayback(PlayType.NET, id, playlistId);
        logger.debug("Net playback started for ID: {}, Playlist ID: {}", id, playlistId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/stop/cluster/{id}")
    public ResponseEntity<Void> stopClusterPlayback(@PathVariable Long id) {
        logger.info("Stopping cluster playback for ID: {}", id);
        playbackService.stopPlayback(PlayType.CLUSTER, id);
        logger.debug("Cluster playback stopped for ID: {}", id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/stop/net/{id}")
    public ResponseEntity<Void> stopNetPlayback(@PathVariable Long id) {
        logger.info("Stopping net playback for ID: {}", id);
        playbackService.stopPlayback(PlayType.NET, id);
        logger.debug("Net playback stopped for ID: {}", id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/skip/cluster/{id}")
    public ResponseEntity<Void> skipClusterPlayback(@PathVariable Long id) {
        logger.info("Skipping cluster playback for ID: {}", id);
        playbackService.skipPlayback(PlayType.CLUSTER, id);
        logger.debug("Cluster playback skipped for ID: {}", id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/skip/net/{id}")
    public ResponseEntity<Void> skipNetPlayback(@PathVariable Long id) {
        logger.info("Skipping net playback for ID: {}", id);
        playbackService.skipPlayback(PlayType.NET, id);
        logger.debug("Net playback skipped for ID: {}", id);
        return ResponseEntity.ok().build();
    }



}
