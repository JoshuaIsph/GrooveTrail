package at.qe.skeleton.tests;

import at.qe.skeleton.model.*;
import at.qe.skeleton.services.playback.PlaybackService;
import at.qe.skeleton.services.RaspberryService;
import at.qe.skeleton.services.playback.ClusterPlaybackStrategy;
import at.qe.skeleton.services.playback.NetPlaybackStrategy;
import at.qe.skeleton.services.playback.PlaybackStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PlaybackServiceTest {

    @Mock
    private RaspberryService raspberryService;

    @Mock
    private ClusterPlaybackStrategy clusterStrategy;

    @Mock
    private NetPlaybackStrategy netStrategy;

    @InjectMocks
    private PlaybackService playbackService;

    private Raspberry raspberry1;
    private Raspberry raspberry2;
    private Long clusterId = 1L;
    private Long netId = 2L;

    @BeforeEach
    public void setup() {
        // Create test raspberries
        raspberry1 = new Raspberry();
        raspberry1.setId(1L);
        raspberry1.setAddress("192.168.1.1");

        raspberry2 = new Raspberry();
        raspberry2.setId(2L);
        raspberry2.setAddress("192.168.1.2");

        // Set up the strategy map manually since @InjectMocks doesn't handle it
        Map<PlayType, PlaybackStrategy> strategies = new HashMap<>();
        strategies.put(PlayType.CLUSTER, clusterStrategy);
        strategies.put(PlayType.NET, netStrategy);
        ReflectionTestUtils.setField(playbackService, "playbackStrategies", strategies);
    }

    @Test
    public void testStartPlaybackWithClusterStrategy() {
        // Arrange
        List<Raspberry> clusterRaspberries = Arrays.asList(raspberry1);
        when(clusterStrategy.getTargetRaspberries(clusterId)).thenReturn(clusterRaspberries);
        Long playlistId = 10L;

        // Act
        playbackService.startPlayback(PlayType.CLUSTER, clusterId, playlistId);

        // Assert
        verify(clusterStrategy).getTargetRaspberries(clusterId);
        verify(raspberryService).postToRaspberry(eq("http://192.168.1.1:8000/start/" + playlistId), eq(null));
        verify(raspberryService, never()).postToRaspberry(eq("http://192.168.1.2:8000/start/" + playlistId), any());
    }

    @Test
    public void testStartPlaybackWithNetStrategy() {
        // Arrange
        List<Raspberry> netRaspberries = Arrays.asList(raspberry1, raspberry2);
        when(netStrategy.getTargetRaspberries(netId)).thenReturn(netRaspberries);
        Long playlistId = 10L;

        // Act
        playbackService.startPlayback(PlayType.NET, netId, playlistId);

        // Assert
        verify(netStrategy).getTargetRaspberries(netId);
        verify(raspberryService).postToRaspberry(eq("http://192.168.1.1:8000/start/" + playlistId), eq(null));
        verify(raspberryService).postToRaspberry(eq("http://192.168.1.2:8000/start/" + playlistId), eq(null));
    }

    @Test
    public void testStopPlaybackWithClusterStrategy() {
        // Arrange
        List<Raspberry> clusterRaspberries = Arrays.asList(raspberry1);
        when(clusterStrategy.getTargetRaspberries(clusterId)).thenReturn(clusterRaspberries);

        // Act
        playbackService.stopPlayback(PlayType.CLUSTER, clusterId);

        // Assert
        verify(clusterStrategy).getTargetRaspberries(clusterId);
        verify(raspberryService).postToRaspberry(eq("http://192.168.1.1:8000/stop"), eq(null));
        verify(raspberryService, never()).postToRaspberry(eq("http://192.168.1.2:8000/stop"), any());
    }

    @Test
    public void testStopPlaybackWithNetStrategy() {
        // Arrange
        List<Raspberry> netRaspberries = Arrays.asList(raspberry1, raspberry2);
        when(netStrategy.getTargetRaspberries(netId)).thenReturn(netRaspberries);

        // Act
        playbackService.stopPlayback(PlayType.NET, netId);

        // Assert
        verify(netStrategy).getTargetRaspberries(netId);
        verify(raspberryService).postToRaspberry(eq("http://192.168.1.1:8000/stop"), eq(null));
        verify(raspberryService).postToRaspberry(eq("http://192.168.1.2:8000/stop"), eq(null));
    }

    @Test
    public void testSkipPlaybackWithClusterStrategy() {
        // Arrange
        List<Raspberry> clusterRaspberries = Arrays.asList(raspberry1);
        when(clusterStrategy.getTargetRaspberries(clusterId)).thenReturn(clusterRaspberries);

        // Act
        playbackService.skipPlayback(PlayType.CLUSTER, clusterId);

        // Assert
        verify(clusterStrategy).getTargetRaspberries(clusterId);
        verify(raspberryService).postToRaspberry(eq("http://192.168.1.1:8000/skip"), eq(null));
        verify(raspberryService, never()).postToRaspberry(eq("http://192.168.1.2:8000/skip"), any());
    }

    @Test
    public void testSkipPlaybackWithNetStrategy() {
        // Arrange
        List<Raspberry> netRaspberries = Arrays.asList(raspberry1, raspberry2);
        when(netStrategy.getTargetRaspberries(netId)).thenReturn(netRaspberries);

        // Act
        playbackService.skipPlayback(PlayType.NET, netId);

        // Assert
        verify(netStrategy).getTargetRaspberries(netId);
        verify(raspberryService).postToRaspberry(eq("http://192.168.1.1:8000/skip"), eq(null));
        verify(raspberryService).postToRaspberry(eq("http://192.168.1.2:8000/skip"), eq(null));
    }

    @Test
    public void testInvalidPlayType() {
        // Arrange - create a map with a null strategy
        Map<PlayType, PlaybackStrategy> strategies = new HashMap<>();
        strategies.put(PlayType.CLUSTER, clusterStrategy);
        strategies.put(PlayType.NET, null);
        ReflectionTestUtils.setField(playbackService, "playbackStrategies", strategies);

        // Act & Assert
        Long playlistId = 10L;
        assertThrows(IllegalArgumentException.class, () -> playbackService.startPlayback(PlayType.NET, netId, playlistId));
    }
}
