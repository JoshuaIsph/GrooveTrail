package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import org.springframework.stereotype.Service;

@Service
public class RoomCreateMapper implements DTOMapper<Room, RoomCreateDTO> {
    @Override
    public RoomCreateDTO mapTo(Room entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Room mapFrom(RoomCreateDTO dto) {
        Room room = new Room();
        room.setName(dto.name());
        room.setDescription(dto.description());
        room.setModeConfig(new ModeConfig());
        return room;
    }
}