package at.qe.skeleton.services.playback;

import at.qe.skeleton.exceptions.AccessDeniedException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.model.State;
import at.qe.skeleton.services.NotificationService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.RaspberryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;



@Service
@PreAuthorize("isAuthenticated()")
public class PlaybackService {
    private final RaspberryService raspberryService;
    private final Map<PlayType, PlaybackStrategy> playbackStrategies;
    private final NotificationService notificationService;
    private final PlaylistService playlistService;


    @Autowired
    public PlaybackService(RaspberryService raspberryService,
                           ClusterPlaybackStrategy clusterStrategy,
                           NetPlaybackStrategy netStrategy, NotificationService notificationService, PlaylistService playlistService) {
        this.raspberryService = raspberryService;

        // Initialize strategies map
        this.playbackStrategies = new HashMap<>();
        this.playbackStrategies.put(PlayType.CLUSTER, clusterStrategy);
        this.playbackStrategies.put(PlayType.NET, netStrategy);
        this.notificationService = notificationService;
        this.playlistService = playlistService;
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
            notificationService.callRaspberry(HttpMethod.POST, url, null);
        }

        //set the playing state to false
        strategy.setPlayingState(id, false);

        strategy.updateStopTimeStamp(id, LocalDateTime.now());

        notificationService.sendPlaybackState(
                PlaybackActionType.STOP,
                playType,
                id,
                strategy.getNetUsers(id)
        );
    }


    /**
     * Starts playback for a cluster or net depending on the playType.
     * Checks if the playlist is in a valid state (not DRAFT or PRIVATE unless owned by the current user).
     * @param playType flag for cluster or net
     * @param id the ID of the cluster or net
     */
    public void startPlayback(PlayType playType, Long id, Long playlistId) {
        PlaybackStrategy strategy = playbackStrategies.get(playType);
        Playlist playlist = playlistService.getPlaylist(playlistId);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown playback type: " + playType);
        }

        if (playlist.getState() == State.DRAFT) {
            throw new InvalidEntityException("Draft playlists cannot be played.");
        }

        if (playlist.getState() == State.PRIVATE){
            String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
            if (!playlist.getOwner().getUsername().equals(currentUser)) {
                throw new AccessDeniedException("You are not allowed to play this private playlist.");
            }
        }

        List<Raspberry> raspberries = strategy.getTargetRaspberries(id);

        for (Raspberry raspberry : raspberries) {
            String address = raspberry.getAddress();
            String url = "http://" + address + ":8000/playlist/"+ playlistId + "/start" ;

            // send a request to start playback
            notificationService.callRaspberry(HttpMethod.POST, url, null);
        }

        //set the playing state to true
        strategy.setPlayingState(id, true);

        //update the current playlist
        strategy.updateCurrentPlaylist(id, playlistId);

        //takes the ID of the cluster or net and the corresponding songId and updates it
        strategy.updateCurrentSongId(id, raspberryService.getCurrentSongId(raspberries.getFirst().getId()));

        //sets the timestamp for the start of the playback
        strategy.updateStartTimeStamp(id, LocalDateTime.now());


        notificationService.sendPlaybackState(
                PlaybackActionType.START,
                playType,
                id,
                strategy.getNetUsers(id)
        );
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
            notificationService.callRaspberry(HttpMethod.POST, url, null);
        }

        //takes the ID of the cluster or net and the corresponding songId and updates it
        strategy.updateCurrentSongId(id, raspberryService.getCurrentSongId(raspberries.getFirst().getId()));

        //sets the timestamp for the start of the playback
        strategy.updateStartTimeStamp(id, LocalDateTime.now());


        notificationService.sendPlaybackState(
                PlaybackActionType.SKIP,
                playType,
                id,
                strategy.getNetUsers(id)
        );
    }

}
