package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RaspberryRoomDTO;
import at.qe.skeleton.model.Room;
import org.springframework.stereotype.Service;

@Service
public class RaspberryRoomMapper {
    private final ModeConfigMapper modeConfigMapper;

    public RaspberryRoomMapper(ModeConfigMapper modeConfigMapper) {
        this.modeConfigMapper = modeConfigMapper;
    }

    public RaspberryRoomDTO mapTo(Room room) {
        String macAddress = null;
        if (room.getSensorStation() != null) {
            macAddress = room.getSensorStation().getMacAddress();
        }

        return new RaspberryRoomDTO(
                room.getId(),
                room.getBuilding().getId(),
                macAddress,
                room.getName(),
                room.getDescription(),
                modeConfigMapper.mapTo(room.getModeConfig())
        );
    }

    public Room mapFrom(RaspberryRoomDTO dto) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
