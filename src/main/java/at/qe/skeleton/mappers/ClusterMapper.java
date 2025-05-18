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
        private final CurrentModeConfigMapper currentModeConfigMapper;
        private final ModeConfigMapper modeConfigMapper;
        private final RaspberryService raspberryService;
        private final ClusterService clusterService;

        @Autowired
        public ClusterMapper(PlaylistService playlistService,
                        NetService netService,
                        RaspberryService raspberryService,
                        ClusterService clusterService, ModeConfigMapper modeConfigMapper,
                        CurrentModeConfigMapper currentModeConfigMapper) {

                this.playlistService = playlistService;
                this.netService = netService;
                this.raspberryService = raspberryService;
                this.clusterService = clusterService;
                this.modeConfigMapper = modeConfigMapper;
                this.currentModeConfigMapper = currentModeConfigMapper;
        }

        @Override
        public ClusterDTO mapTo(Cluster cluster) {

                if (cluster == null) {
                        return null;
                }

                Set<Long> raspberryIds = cluster.getRaspberries() != null ? cluster.getRaspberries().stream()
                                .map(Raspberry::getId)
                                .collect(Collectors.toSet()) : Collections.emptySet();

                if (cluster.getCurrentPlaylist() != null) {
                        return new ClusterDTO(
                                        cluster.getId(),
                                        cluster.getName(),
                                        cluster.getDefaultPlaylist().getId(),
                                        cluster.getCurrentPlaylist().getId(),
                                        cluster.getNet().getId(),
                                        raspberryIds,
                                        modeConfigMapper.mapTo(cluster.getModeConfig()),
                                        currentModeConfigMapper.mapTo(cluster.getModeConfig()));// TODO potentially
                                                                                                // redundant

                } else {
                        return new ClusterDTO(
                                        cluster.getId(),
                                        cluster.getName(),
                                        cluster.getDefaultPlaylist().getId(),
                                        null,
                                        cluster.getNet().getId(),
                                        raspberryIds,
                                        modeConfigMapper.mapTo(cluster.getModeConfig()),
                                        currentModeConfigMapper.mapTo(cluster.getModeConfig()));// TODO potentially
                                                                                                // redundant
                }
        }

        @Override
        public Cluster mapFrom(ClusterDTO dto) {

                if (dto == null) {
                        return null;
                }

                if (dto.id() == null) {
                        throw new IllegalArgumentException("ID cannot be null");
                }

                Cluster cluster = clusterService.getCluster(dto.id())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Cluster with ID " + dto.id() + " not found"));

                cluster.setNet(netService.getNet(dto.netId()));

                cluster.setDefaultPlaylist(playlistService.getPlaylist(dto.defaultPlaylistId())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Playlist with ID " + dto.defaultPlaylistId() + " not found")));

                if (dto.currentPlaylistId() != null) {
                        cluster.setCurrentPlaylist(playlistService.getPlaylist(dto.currentPlaylistId())
                                        .orElseThrow(() -> new EntityNotFoundException(
                                                        "Playlist with ID " + dto.currentPlaylistId() + " not found")));
                } else {
                        cluster.setCurrentPlaylist(null);
                }

                cluster.setName(dto.name());

                if (dto.raspberryIds() == null || dto.raspberryIds().isEmpty()) {
                        cluster.setRaspberries(null);
                } else {

                        cluster.setRaspberries(dto.raspberryIds().stream()
                                        .map(id -> raspberryService.getRaspberry(id)
                                                        .orElseThrow(() -> new EntityNotFoundException(
                                                                        "Raspberry with ID " + id + " not found")))
                                        .collect(Collectors.toSet()));
                }
                cluster.setModeConfig(modeConfigMapper.mapFrom(dto.modeConfig()));
                return cluster;
        }
}