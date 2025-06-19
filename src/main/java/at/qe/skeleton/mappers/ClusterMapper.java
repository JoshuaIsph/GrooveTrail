package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.RaspberryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ClusterMapper implements DTOMapper<Cluster, ClusterDTO> {

        private final RaspberryService raspberryService;
        private final NetMapper netMapper;
        private final PlaylistMapper playlistMapper;
        private final ModeConfigMapper modeConfigMapper;
        private final NetService netService;
        private final RaspberryMapper raspberryMapper;

        @Autowired
        public ClusterMapper(RaspberryService raspberryService,
                             NetMapper netMapper,
                             PlaylistMapper playlistMapper,
                             ModeConfigMapper modeConfigMapper, NetService netService, RaspberryMapper raspberryMapper) {
                this.raspberryService = raspberryService;
                this.netMapper = netMapper;
                this.playlistMapper = playlistMapper;
                this.modeConfigMapper = modeConfigMapper;
                this.netService = netService;
                this.raspberryMapper = raspberryMapper;
        }

        @Override
        public ClusterDTO mapTo(Cluster cluster) {
                Set<Raspberry> raspberries = new HashSet<>();
                if (cluster.getRaspberries() != null && !cluster.getRaspberries().isEmpty()) {
                        raspberries = new HashSet<>(cluster.getRaspberries());
                }
                return new ClusterDTO(
                        cluster.getId(),
                        cluster.getName(),
                        cluster.getNet().getId(),
                        playlistMapper.mapTo(cluster.getDefaultPlaylist()),
                        playlistMapper.mapTo(cluster.getCurrentPlaylist()),
                        raspberries.stream().map(Raspberry::getId).collect(Collectors.toSet()),
                        modeConfigMapper.mapTo(cluster.getModeConfig()),
                        cluster.isPlaying(),
                        cluster.getCurrentSongId(),
                        cluster.getStartTimeStamp(),
                        cluster.getStopTimeStamp());
        }

        @Override
        public Cluster mapFrom(ClusterDTO dto) {
                if (null == dto) {
                        return null;
                }

                Cluster cluster = new Cluster();
                cluster.setId(dto.id());
                cluster.setName(dto.name());
                Net net = netService.getNet(dto.netId());
                cluster.setNet(net);
                cluster.setDefaultPlaylist(playlistMapper.mapFrom(dto.defaultPlaylist()));
                cluster.setCurrentPlaylist(playlistMapper.mapFrom(dto.currentPlaylist()));
                Set<Raspberry> raspberries = dto.raspberryIds().stream().map(raspberryService::getRaspberry)
                        .collect(Collectors.toSet());
                cluster.setRaspberries(raspberries);
                cluster.setModeConfig(modeConfigMapper.mapFrom(dto.modeConfig()));
                cluster.setIsPlaying(dto.isPlaying());
                cluster.setCurrentSongId(dto.currentSongId());
                cluster.setStartTimeStamp(dto.startTimeStamp());
                cluster.setStopTimeStamp(dto.stopTimeStamp());
                return cluster;
        }
}