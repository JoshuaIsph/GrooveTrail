package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.BuildingResponseDTO;
import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.model.Building;
import org.springframework.stereotype.Service;

@Service
public class BuildingResponseMapper implements DTOMapper<Building, BuildingResponseDTO> {
    @Override
    public BuildingResponseDTO mapTo(Building entity) {
        return new BuildingResponseDTO(
                entity.getId(),
                entity.getAddress(),
                entity.getRooms().stream()
                        .map(room -> new RoomDTO(room.getId(), room.isNightModeEnabled(), room.getNightStartTime(), room.getNightEndTime()))
                        .toList()
        );
    }

    @Override
    public Building mapFrom(BuildingResponseDTO dto) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
