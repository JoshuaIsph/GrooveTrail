package at.qe.skeleton.services.playback;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.RaspberryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete strategy for network-level playback operations.
 */
@Component
public class NetPlaybackStrategy implements PlaybackStrategy {
    
    private final RaspberryService raspberryService;
    private final NetService netService;
    
    @Autowired
    public NetPlaybackStrategy(RaspberryService raspberryService, NetService netService) {
        this.raspberryService = raspberryService;
        this.netService = netService;
    }
    
    @Override
    public List<Raspberry> getTargetRaspberries(Long netId) {
        Net net = netService.getNet(netId);
        return net.getClusters().stream()
                .flatMap(cluster -> raspberryService.getRaspberriesByCluster(cluster).stream())
                .collect(Collectors.toList());
    }
    
    @Override
    public String getDescription() {
        return "Network";
    }
}