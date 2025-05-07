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
        Net net = netService.getNet(dto.netId())
                .orElseThrow(() -> new EntityNotFoundException("Net with ID " + dto.netId() + " not found"));

        Playlist playlist = playlistService.getPlaylist(dto.playlistId())
                .orElseThrow(() -> new EntityNotFoundException("Playlist with ID " + dto.playlistId() + " not found"));

        return switch (dto) {
            case ClusterBaseCreateDTO base -> {
                Cluster cluster = new Cluster();
                cluster.setName(base.name());
                cluster.setNet(net);
                cluster.setDefaultPlaylist(playlist);
                yield cluster;
            }
            case ClusterEcoCreateDTO eco -> {
                EcoCluster ecoCluster = new EcoCluster();
                ecoCluster.setName(eco.name());
                ecoCluster.setNet(net);
                ecoCluster.setDefaultPlaylist(playlist);
                ecoCluster.setTimeoutDuration(eco.timeoutDuration());
                yield ecoCluster;
            }
            case ClusterTimedCreateDTO timed -> {
                Playlist timedPlaylist = playlistService.getPlaylist(timed.timedPlaylistId())
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Timed Playlist with ID " + timed.timedPlaylistId() + " not found"));

                TimedPlaybackCluster timedCluster = new TimedPlaybackCluster();
                timedCluster.setName(timed.name());
                timedCluster.setNet(net);
                timedCluster.setDefaultPlaylist(playlist);
                timedCluster.setStartTime(timed.startTime());
                timedCluster.setEndTime(timed.endTime());
                timedCluster.setTimedPlaylist(timedPlaylist);
                yield timedCluster;
            }
        };
    }
}