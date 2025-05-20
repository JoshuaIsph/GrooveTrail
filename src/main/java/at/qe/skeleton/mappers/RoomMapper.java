package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.model.ModeConfig;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class RoomMapper implements DTOMapper<Room, RoomDTO> {

    private final ModeConfigMapper modeConfigMapper;

    @Autowired
    public RoomMapper(ModeConfigMapper modeConfigMapper) {
        this.modeConfigMapper = modeConfigMapper;
    }

    @Override
    public RoomDTO mapTo(Room room) {
        return new RoomDTO(
                room.getId(),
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
        room.setModeConfig(modeConfigMapper.mapFrom(roomDto.modeConfig()));

        return room;
    }
}