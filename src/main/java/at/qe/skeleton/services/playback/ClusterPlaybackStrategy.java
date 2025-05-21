package at.qe.skeleton.services.playback;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.RaspberryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Concrete strategy for cluster-level playback operations.
 */
@Component
public class ClusterPlaybackStrategy implements PlaybackStrategy {
    
    private final RaspberryService raspberryService;
    private final ClusterService clusterService;
    
    @Autowired
    public ClusterPlaybackStrategy(RaspberryService raspberryService, ClusterService clusterService) {
        this.raspberryService = raspberryService;
        this.clusterService = clusterService;
    }
    
    @Override
    public List<Raspberry> getTargetRaspberries(Long clusterId) {
        Cluster cluster = clusterService.getCluster(clusterId);
        return raspberryService.getRaspberriesByCluster(cluster);
    }
    
    @Override
    public String getDescription() {
        return "Cluster";
    }
}