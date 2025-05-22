package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.BuildingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class RoomMapper implements DTOMapper<Room, RoomDTO> {

    private final ModeConfigMapper modeConfigMapper;
    private final BuildingService buildingService;

    @Autowired
    public RoomMapper(ModeConfigMapper modeConfigMapper, BuildingService buildingService) {
        this.modeConfigMapper = modeConfigMapper;
        this.buildingService = buildingService;
    }

    @Override
    public RoomDTO mapTo(Room room) {
        return new RoomDTO(
                room.getId(),
                room.getBuilding().getId(),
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
        room.setBuilding(buildingService.getBuilding(roomDto.buildingId()));
        room.setModeConfig(modeConfigMapper.mapFrom(roomDto.modeConfig()));

        return room;
    }
}