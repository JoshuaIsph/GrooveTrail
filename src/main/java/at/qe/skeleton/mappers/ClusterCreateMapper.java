package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.RaspberryService;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ClusterCreateMapper implements DTOMapper<Cluster, ClusterCreateDTO> {

    private final RaspberryService raspberryService;
    private final NetService netService;
    private final PlaylistService playlistService;

    public ClusterCreateMapper(RaspberryService raspberryService, NetService netService, PlaylistService playlistService) {
        this.raspberryService = raspberryService;
        this.netService = netService;
        this.playlistService = playlistService;
    }

    @Override
    public ClusterCreateDTO mapTo(Cluster entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Cluster mapFrom(ClusterCreateDTO dto) {
        ModeConfig config = new ModeConfig();
        Net net = netService.getNet(dto.netId());

        Cluster cluster = new Cluster();
        cluster.setName(dto.name());
        cluster.setNet(net);
        config.setParent(net.getModeConfig());
        cluster.setDefaultPlaylist(playlistService.getPlaylist(dto.playlistId()));
        cluster.setModeConfig(config);
        return cluster;
    }
}