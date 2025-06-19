package at.qe.skeleton.services.playback;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.RaspberryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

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
        Cluster cluster = clusterService.getCluster(clusterId);
        cluster.setIsPlaying(isPlaying);
        clusterService.saveCluster(cluster);
    }

    @Override
    public void updateCurrentPlaylist(Long clusterId, Long playlistId) {
        Cluster cluster = clusterService.getCluster(clusterId);
        cluster.setCurrentPlaylist(playlistService.getPlaylist(playlistId));
        clusterService.saveCluster(cluster);
    }
    
    @Override
    public String getDescription() {
        return "Cluster";
    }
}