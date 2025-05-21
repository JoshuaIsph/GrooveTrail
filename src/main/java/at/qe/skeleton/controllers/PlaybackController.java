package at.qe.skeleton.controllers;


import at.qe.skeleton.model.PlayType;
import at.qe.skeleton.services.playback.PlaybackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/playback")
public class PlaybackController {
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
