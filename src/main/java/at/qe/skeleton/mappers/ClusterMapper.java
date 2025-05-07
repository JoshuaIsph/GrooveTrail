package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.RaspberryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ClusterMapper implements DTOMapper<Cluster, ClusterDTO> {


    private final PlaylistService playlistService;
    private final NetService netService;
    private final RaspberryService raspberryService;
    private final ClusterService clusterService;

    @Autowired
    public ClusterMapper(PlaylistService playlistService,
                         NetService netService,
                         RaspberryService raspberryService,
                         ClusterService clusterService){

        this.playlistService = playlistService;
        this.netService = netService;
        this.raspberryService = raspberryService;
        this.clusterService = clusterService;
    }

    @Override
    public ClusterDTO mapTo(Cluster cluster) {

        if (cluster == null) {
            return null;
        }

        Set<Long> raspberryIds = cluster.getRaspberries() != null ?
                cluster.getRaspberries().stream()
                        .map(Raspberry::getId)
                        .collect(Collectors.toSet()) :
                Collections.emptySet();

        if (cluster instanceof EcoCluster eco) {
            return new ClusterEcoDTO(
                    eco.getId(),
                    eco.getName(),
                    eco.getNet().getId(),
                    eco.getPlaylist().getId(),
                    raspberryIds,
                    eco.getTimeoutDuration()
            );
        } else if (cluster instanceof TimedPlaybackCluster timed) {
            return new ClusterTimedDTO(
                    timed.getId(),
                    timed.getName(),
                    timed.getNet().getId(),
                    timed.getPlaylist().getId(),
                    raspberryIds,
                    timed.getStartTime(),
                    timed.getEndTime(),
                    timed.getTimedPlaylist().getId()
            );
        } else {
            return new ClusterBaseDTO(
                    cluster.getId(),
                    cluster.getName(),
                    cluster.getNet().getId(),
                    cluster.getPlaylist().getId(),
                    raspberryIds
            );
        }
    }

    @Override
    public Cluster mapFrom(ClusterDTO dto) {

        if(dto == null) {
            return null;
        }

        if (dto.id() == null)
        {
            throw new IllegalArgumentException("ID cannot be null");
        }

        Cluster cluster = clusterService.getCluster(dto.id())
                .orElseThrow(() -> new EntityNotFoundException("Cluster with ID " + dto.id() + " not found"));

        cluster.setNet(netService.getNet(dto.netId())
                .orElseThrow(() -> new EntityNotFoundException("Net with ID " + dto.netId() + " not found")));

        cluster.setPlaylist(playlistService.getPlaylist(dto.playlistId())
                .orElseThrow(() -> new EntityNotFoundException("Playlist with ID " + dto.playlistId() + " not found")));

        cluster.setName(dto.name());

        if (dto.rasperryIds() != null) {
            Set<Raspberry> raspberries = dto.rasperryIds().stream()
                    .map(raspberryService::getRaspberry)
                    .flatMap(r -> r.stream())
                    .collect(Collectors.toSet());
            cluster.setRaspberries(raspberries);
        } else {
            cluster.setRaspberries(Collections.emptySet());
        }


        if(dto instanceof ClusterBaseDTO)
        {
            return cluster;
        } else if (dto instanceof ClusterEcoDTO ecoDTO) {
            EcoCluster ecoCluster = (EcoCluster) cluster;
            ecoCluster.setTimeoutDuration(ecoDTO.timeoutDuration());
            return ecoCluster;
        } else if (dto instanceof ClusterTimedDTO timedDTO) {
            TimedPlaybackCluster timedCluster = (TimedPlaybackCluster) cluster;
            timedCluster.setStartTime(timedDTO.startTime());
            timedCluster.setEndTime(timedDTO.endTime());
            timedCluster.setTimedPlaylist(playlistService.getPlaylist(timedDTO.timedPlaylistId())
                    .orElseThrow(() -> new EntityNotFoundException("Timed Playlist with ID " + timedDTO.timedPlaylistId() + " not found")));
            return timedCluster;
        } else {
            throw new IllegalArgumentException("Unsupported DTO type: " + dto.getClass().getName());
        }
    }
}