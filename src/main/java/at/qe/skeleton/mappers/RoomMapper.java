package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.BuildingService;
import at.qe.skeleton.services.SensorStationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class RoomMapper implements DTOMapper<Room, RoomDTO> {

    private final ModeConfigMapper modeConfigMapper;
    private final BuildingService buildingService;
    private final SensorStationService sensorStationService;

    @Autowired
    public RoomMapper(ModeConfigMapper modeConfigMapper, BuildingService buildingService, SensorStationService sensorStationService) {
        this.modeConfigMapper = modeConfigMapper;
        this.buildingService = buildingService;
        this.sensorStationService = sensorStationService;
    }

    @Override
    public RoomDTO mapTo(Room room) {
        return new RoomDTO(
                room.getId(),
                room.getBuilding().getId(),
                room.getSensorStation() != null ? room.getSensorStation().getId() : null,
                room.getName(),
                room.getDescription(),
                modeConfigMapper.mapTo(room.getModeConfig())
        );
    }

    @Override
    public Room mapFrom(RoomDTO roomDto) {
        if (null == roomDto) {
            return null;
        }

        Room room = new Room();

        room.setId(roomDto.id());
        room.setName(roomDto.name());
        room.setDescription(roomDto.description());
        if (roomDto.buildingId() != null) {
            room.setBuilding(buildingService.getBuilding(roomDto.buildingId()));
        }
        room.setModeConfig(modeConfigMapper.mapFrom(roomDto.modeConfig()));
        if (roomDto.sensorStationId() != null) {
            room.setSensorStation(sensorStationService.getSensorStation(roomDto.sensorStationId()));
        }

        return room;
    }
}