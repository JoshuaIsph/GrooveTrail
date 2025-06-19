package at.qe.skeleton.services.playback;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.RaspberryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * Concrete strategy for cluster-level playback operations.
 */
@Component
public class ClusterPlaybackStrategy implements PlaybackStrategy {
    
    private final RaspberryService raspberryService;
    private final ClusterService clusterService;
    private final PlaylistService playlistService;
    
    @Autowired
    public ClusterPlaybackStrategy(RaspberryService raspberryService, ClusterService clusterService, PlaylistService playlistService) {
        this.raspberryService = raspberryService;
        this.clusterService = clusterService;
        this.playlistService = playlistService;
    }
    
    @Override
    public List<Raspberry> getTargetRaspberries(Long clusterId) {
        Cluster cluster = clusterService.getCluster(clusterId);
        return raspberryService.getRaspberriesByCluster(cluster);
    }

    @Override
    public Collection<Userx> getNetUsers(Long clusterId) {
        Cluster cluster = clusterService.getCluster(clusterId);
        return cluster.getNet().getMembers();
    }

    @Override
    public void setPlayingState(Long clusterId, boolean isPlaying) {
        clusterService.updateIsPlaying(clusterId, isPlaying);
    }

    @Override
    public void updateCurrentPlaylist(Long clusterId, Long playlistId) {
        clusterService.updateCurrentPlaylist(clusterId, playlistService.getPlaylist(playlistId));
    }

    @Override
    public void updateCurrentSongId(Long clusterId, Long songId) {
        Cluster cluster = clusterService.getCluster(clusterId);
        cluster.setCurrentSongId(songId);
        clusterService.saveCluster(cluster);
    }

    @Override
    public void updateStartTimeStamp(Long clusterId, LocalDateTime timeStamp) {
        Cluster cluster = clusterService.getCluster(clusterId);
        cluster.setStartTimeStamp(timeStamp);
        clusterService.saveCluster(cluster);
    }

    @Override
    public Long getCurrentSongId(Long clusterId) {
        Cluster cluster = clusterService.getCluster(clusterId);
        return cluster.getCurrentSongId();
    }

    @Override
    public void updateStopTimeStamp(Long clusterId, LocalDateTime timeStamp) {
        Cluster cluster = clusterService.getCluster(clusterId);
        cluster.setStopTimeStamp(timeStamp);
        clusterService.saveCluster(cluster);
    }


    @Override
    public String getDescription() {
        return "Cluster";
    }
}