package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.BuildingDTO;
import at.qe.skeleton.model.Building;
import org.springframework.stereotype.Service;

@Service
public class BuildingMapper implements DTOMapper<Building, BuildingDTO> {
    private final RoomMapper roomMapper;

    public BuildingMapper(RoomMapper roomMapper) {
        this.roomMapper = roomMapper;
    }

    @Override
    public BuildingDTO mapTo(Building entity) {
        return new BuildingDTO(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getAddress(),
                entity.getRooms().stream().map(roomMapper::mapTo)
                        .toList()
        );
    }

    @Override
    public Building mapFrom(BuildingDTO dto) {
        Building building = new Building();
        building.setId(dto.id());
        building.setName(dto.name());
        building.setDescription(dto.description());
        building.setAddress(dto.address());
        if (dto.rooms() != null) {
            building.setRooms(dto.rooms().stream().map(roomMapper::mapFrom).toList());
        } else {
            building.setRooms(new java.util.ArrayList<>());
        }
        return building;
    }
}
