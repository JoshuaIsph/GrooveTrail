package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RaspberrySyncDTO;
import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.services.ModeConfigService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RaspberrySyncMapper {

    private final PlaylistMapper playlistResponseMapper;
    private final RoomMapper roomMapper;
    private final ModeConfigService modeConfigService;

    public RaspberrySyncMapper(PlaylistMapper playlistResponseMapper, RoomMapper roomMapper, ModeConfigService modeConfigService) {
        this.playlistResponseMapper = playlistResponseMapper;
        this.roomMapper = roomMapper;
        this.modeConfigService = modeConfigService;
    }

    public RaspberrySyncDTO mapTo(Raspberry raspberry) {
        if (raspberry == null) {
            return null;
        }

        Cluster cluster = raspberry.getCluster();

        PlaylistDTO defaultPlaylist = playlistResponseMapper.mapTo(cluster.getDefaultPlaylist());
        PlaylistDTO currentPlaylist = playlistResponseMapper.mapTo(cluster.getCurrentPlaylist());
        List<SensorStation> sensorStations = raspberry.getSensorStations();
        List<Room> rooms = sensorStations.stream().map(SensorStation::getRoom).toList();
        rooms.forEach(room -> room.setModeConfig(modeConfigService.getEffectiveConfig(room.getModeConfig())));
        List<RoomDTO> roomDTOS = rooms.stream().map(roomMapper::mapTo).toList();
        // figure out modes and timed playback in cluster service
        return new RaspberrySyncDTO(
                raspberry.getCluster().getId(),
                roomDTOS,
                defaultPlaylist,
                currentPlaylist
        );
    }
}
