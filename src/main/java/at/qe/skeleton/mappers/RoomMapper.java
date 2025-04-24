package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class RoomMapper implements DTOMapper<Room, RoomDTO> {

    private final RoomService roomService;

    @Autowired
    public RoomMapper(RoomService roomService) {
        this.roomService = roomService;
    }

    @Override
    public RoomDTO mapTo(Room room) {
        return new RoomDTO(
                room.getId(),
                room.isNightModeEnabled(),
                room.getNightStartTime(),
                room.getNightEndTime()
        );
    }

    @Override
    public Room mapFrom(RoomDTO roomDto) {
        if (null == roomDto) {
            return null;
        }

        Room room;
        if (null != roomDto.id()) {
            room = roomService.loadRoom(roomDto.id()).orElse(new Room());
        } else {
            room = new Room();
        }

        room.setId(roomDto.id());
        room.setNightModeEnabled(roomDto.nightModeEnabled());
        room.setNightStartTime(roomDto.nightStartTime());
        room.setNightEndTime(roomDto.nightEndTime());

        return room;
    }
}