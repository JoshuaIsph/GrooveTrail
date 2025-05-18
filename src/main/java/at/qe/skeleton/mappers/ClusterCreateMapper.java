package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClusterCreateMapper implements DTOMapper<Cluster, ClusterCreateDTO> {

    private final NetService netService;
    private final PlaylistService playlistService;

    @Autowired
    public ClusterCreateMapper(NetService netService, PlaylistService playlistService) {
        this.netService = netService;
        this.playlistService = playlistService;
    }

    @Override
    public ClusterCreateDTO mapTo(Cluster entity) {
        throw new UnsupportedOperationException("Reverse mapping not enabled.");
    }

    @Override
    public Cluster mapFrom(ClusterCreateDTO dto) {

        ModeConfig config = new ModeConfig();
        config.setActiveMode(ModeType.DEFAULT);
        Net net = netService.getNet(dto.netId());
        Playlist defaultPlaylist = playlistService.getPlaylist(dto.defaultPlaylistId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Playlist with ID " + dto.defaultPlaylistId() + " not found"));
        Cluster cluster = new Cluster();

        cluster.setName(dto.name());
        cluster.setNet(net);
        cluster.setModeConfig(config);
        cluster.setDefaultPlaylist(defaultPlaylist);

        return cluster;

    }
}