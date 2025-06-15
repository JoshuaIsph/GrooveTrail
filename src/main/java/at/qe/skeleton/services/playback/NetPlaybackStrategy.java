package at.qe.skeleton.services.playback;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.RaspberryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete strategy for network-level playback operations.
 */
@Component
public class NetPlaybackStrategy implements PlaybackStrategy {
    
    private final RaspberryService raspberryService;
    private final NetService netService;
    private final ClusterService clusterService;
    private final PlaylistService playlistService;
    
    @Autowired
    public NetPlaybackStrategy(RaspberryService raspberryService, NetService netService, ClusterService clusterService, PlaylistService playlistService) {
        this.raspberryService = raspberryService;
        this.netService = netService;
        this.clusterService = clusterService;
        this.playlistService = playlistService;
    }
    
    @Override
    public List<Raspberry> getTargetRaspberries(Long netId) {
        Net net = netService.getNet(netId);
        return net.getClusters().stream()
                .flatMap(cluster -> raspberryService.getRaspberriesByCluster(cluster).stream())
                .collect(Collectors.toList());
    }

    @Override
    public Collection<Userx> getNetUsers(Long netId) {
        Net net = netService.getNet(netId);
        return net.getMembers();
    }

    @Override
    public void setPlayingState(Long netId, boolean isPlaying) {
        Net net = netService.getNet(netId);
        net.setIsPlaying(isPlaying);

        //set the playing state in every cluster of the net
        for (Cluster cluster : net.getClusters()) {
            cluster.setIsPlaying(isPlaying);
            clusterService.saveCluster(cluster);
        }
        netService.saveNet(net);
    }

    @Override
    public void updateCurrentPlaylist(Long netId, Long playlistId) {
        Net net = netService.getNet(netId);
        net.setCurrentPlaylist(playlistService.getPlaylist(playlistId));

        //update the current playlist in every cluster of the net
        for (Cluster cluster : net.getClusters()) {
            cluster.setCurrentPlaylist(playlistService.getPlaylist(playlistId));
            clusterService.saveCluster(cluster);
        }
        netService.saveNet(net);
    }
    
    @Override
    public String getDescription() {
        return "Network";
    }
}