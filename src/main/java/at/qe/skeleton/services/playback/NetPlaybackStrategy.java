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

import java.time.LocalDateTime;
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
        netService.updateIsPlaying(netId, isPlaying);

        //set the playing state in every cluster of the net
        for (Cluster cluster : net.getClusters()) {
            clusterService.updateIsPlaying(cluster.getId(), isPlaying);
        }
    }

    @Override
    public void updateCurrentPlaylist(Long netId, Long playlistId) {
        Net net = netService.getNet(netId);
        netService.updateCurrentPlaylist(netId, playlistService.getPlaylist(playlistId));

        //update the current playlist in every cluster of the net
        for (Cluster cluster : net.getClusters()) {
            clusterService.updateCurrentPlaylist(cluster.getId(), playlistService.getPlaylist(playlistId));
        }
    }

    @Override
    public void updateCurrentSongId(Long netId, Long songId) {
        Net net = netService.getNet(netId);
        net.setCurrentSongId(songId);

        //update the current song ID in every cluster of the net
        for (Cluster cluster : net.getClusters()) {
            cluster.setCurrentSongId(songId);
            clusterService.saveCluster(cluster);
        }
        netService.saveNet(net);
    }

    @Override
    public void updateStartTimeStamp(Long netId, LocalDateTime timeStamp) {
        Net net = netService.getNet(netId);
        net.setStartTimeStamp(timeStamp);

        //update the timestamp in every cluster of the net
        for (Cluster cluster : net.getClusters()) {
            cluster.setStartTimeStamp(timeStamp);
            clusterService.saveCluster(cluster);
        }
        netService.saveNet(net);
    }

    @Override
    public Long getCurrentSongId(Long netId) {
        Net net = netService.getNet(netId);
        return net.getCurrentSongId();
    }

    @Override
    public void updateStopTimeStamp(Long netId, LocalDateTime stopTimeStamp) {
        Net net = netService.getNet(netId);
        net.setStopTimeStamp(stopTimeStamp);

        //update the stop timestamp in every cluster of the net
        for (Cluster cluster : net.getClusters()) {
            cluster.setStopTimeStamp(stopTimeStamp);
            clusterService.saveCluster(cluster);
        }
        netService.saveNet(net);
    }


    @Override
    public String getDescription() {
        return "Network";
    }
}