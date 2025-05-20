package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.RaspberryService;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ClusterCreateMapper implements DTOMapper<Cluster, ClusterCreateDTO> {

    private final RaspberryService raspberryService;

    public ClusterCreateMapper(RaspberryService raspberryService) {
        this.raspberryService = raspberryService;
    }

    @Override
    public ClusterCreateDTO mapTo(Cluster entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Cluster mapFrom(ClusterCreateDTO dto) {
        ModeConfig config = new ModeConfig();
        Cluster cluster = new Cluster();
        cluster.setName(dto.name());
        cluster.setNet(new Net());
        Set<Raspberry> raspberries = new HashSet<>();
        if (dto.raspberryIds() != null) {
            raspberries = dto.raspberryIds().stream().map(raspberryService::getRaspberryById)
                    .collect(Collectors.toSet());
        }
        cluster.setRaspberries(raspberries);
        cluster.setDefaultPlaylist(new Playlist());
        cluster.setModeConfig(config);
        return cluster;
    }
}