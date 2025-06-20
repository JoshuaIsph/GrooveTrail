package at.qe.skeleton.tests;

import at.qe.skeleton.controllers.PlaybackController;
import at.qe.skeleton.model.PlayType;
import at.qe.skeleton.services.playback.PlaybackService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@SpringBootTest
public class PlaybackControllerUnitTest {

    private PlaybackService playbackService;
    private PlaybackController playbackController;

    @BeforeEach
    void setUp() {
        playbackService = Mockito.mock(PlaybackService.class);
        playbackController = new PlaybackController(playbackService);
    }

    @Test
    void testStartClusterPlayback() {
        ResponseEntity<Void> response = playbackController.startClusterPlayback(1L, 2L);
        verify(playbackService, times(1)).startPlayback(PlayType.CLUSTER, 1L, 2L);
        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    void testStartNetPlayback() {
        ResponseEntity<Void> response = playbackController.startNetPlayback(1L, 2L);
        verify(playbackService, times(1)).startPlayback(PlayType.NET, 1L, 2L);
        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    void testStopClusterPlayback() {
        ResponseEntity<Void> response = playbackController.stopClusterPlayback(1L);
        verify(playbackService, times(1)).stopPlayback(PlayType.CLUSTER, 1L);
        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    void testStopNetPlayback() {
        ResponseEntity<Void> response = playbackController.stopNetPlayback(1L);
        verify(playbackService, times(1)).stopPlayback(PlayType.NET, 1L);
        assertEquals(200, response.getStatusCodeValue());
    }
}