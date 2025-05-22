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
    private final RaspberryService raspberryService;
    private final Map<PlayType, PlaybackStrategy> playbackStrategies;


    @Autowired
    public PlaybackService(RaspberryService raspberryService,
                           ClusterPlaybackStrategy clusterStrategy,
                           NetPlaybackStrategy netStrategy) {
        this.raspberryService = raspberryService;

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

        //set the playing state to false
        strategy.setPlayingState(id, false);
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
            String url = "http://" + address + ":8000/playlist/"+ playlistId + "/start" ;

            // send a request to start playback
            raspberryService.postToRaspberry(url, null);
        }

        //set the playing state to true
        strategy.setPlayingState(id, true);

        //update the current playlist
        strategy.updateCurrentPlaylist(id, playlistId);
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
