package at.qe.skeleton.services.playback;

import at.qe.skeleton.model.*;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.RaspberryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.HashMap;



@Service

public class PlaybackService {
    private final NetService netService;
    private final PlaylistService playlistService;
    private final ClusterService clusterService;
    private final RaspberryService raspberryService;
    private final Map<PlayType, PlaybackStrategy> playbackStrategies;


    @Autowired
    public PlaybackService(ClusterService clusterService, RaspberryService raspberryService,
                           ClusterPlaybackStrategy clusterStrategy,
                           NetPlaybackStrategy netStrategy, NetService netService, PlaylistService playlistService) {
        this.clusterService = clusterService;
        this.raspberryService = raspberryService;
        this.netService = netService;
        this.playlistService = playlistService;

        // Initialize strategies map
        this.playbackStrategies = new HashMap<>();
        this.playbackStrategies.put(PlayType.CLUSTER, clusterStrategy);
        this.playbackStrategies.put(PlayType.NET, netStrategy);
    }
    /**
     * Stops playback for a cluster or net depending on the playType.
     * @param playType flag for cluster or net
     * @param id the ID of the cluster or net
     */
    public void stopPlayback(PlayType playType, Long id) {
        PlaybackStrategy strategy = playbackStrategies.get(playType);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown playback type: " + playType);
        }

        List<Raspberry> raspberries = strategy.getTargetRaspberries(id);

        for (Raspberry raspberry : raspberries) {
            String address = raspberry.getAddress();
            String url = "http://" + address + ":8000/stop";

            // send a request to stop playback
            raspberryService.postToRaspberry(url, null);
        }
    }

    /**
     * Starts playback for a cluster or net depending on the playType.
     * @param playType flag for cluster or net
     * @param id the ID of the cluster or net
     */
    public void startPlayback(PlayType playType, Long id, Long playlistId) {
        PlaybackStrategy strategy = playbackStrategies.get(playType);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown playback type: " + playType);
        }

        List<Raspberry> raspberries = strategy.getTargetRaspberries(id);

        for (Raspberry raspberry : raspberries) {
            String address = raspberry.getAddress();
            String url = "http://" + address + ":8000/start/" + playlistId;

            // send a request to start playback
            raspberryService.postToRaspberry(url, null);
        }

        //todo: might need some refactoring and testing
        //update current playlist in cluster and save it

        Playlist playlist = playlistService.getPlaylist(playlistId);

        if (playType == PlayType.CLUSTER) {
            Cluster cluster = clusterService.getCluster(id);
            cluster.setCurrentPlaylist(playlist);
            clusterService.saveCluster(cluster);
        } else {
            Net net = netService.getNet(id);
            net.setCurrentPlaylist(playlist);
            List<Cluster> clusters = clusterService.getClustersByNet(id);
            for (Cluster cluster : clusters) {
                cluster.setCurrentPlaylist(playlist);
                clusterService.saveCluster(cluster);
            }
        }
    }

    /**
     * Skips playback for a cluster or net depending on the playType.
     * @param playType flag for cluster or net
     * @param id the ID of the cluster or net
     */
    public void skipPlayback(PlayType playType, Long id) {
        PlaybackStrategy strategy = playbackStrategies.get(playType);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown playback type: " + playType);
        }

        List<Raspberry> raspberries = strategy.getTargetRaspberries(id);

        for (Raspberry raspberry : raspberries) {
            String address = raspberry.getAddress();
            String url = "http://" + address + ":8000/skip";

            // send a request to skip playback
            raspberryService.postToRaspberry(url, null);
        }
    }

}
