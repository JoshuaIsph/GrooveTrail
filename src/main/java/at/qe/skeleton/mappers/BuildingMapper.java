package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.BuildingDTO;
import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.services.NetService;
import org.springframework.stereotype.Service;

@Service
public class BuildingMapper implements DTOMapper<Building, BuildingDTO> {
    private final RoomMapper roomMapper;
    private final NetService netService;

    public BuildingMapper(RoomMapper roomMapper, NetService netService) {
        this.roomMapper = roomMapper;
        this.netService = netService;
    }

    @Override
    public BuildingDTO mapTo(Building entity) {
        return new BuildingDTO(
                entity.getId(),
                entity.getNet().getId(),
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
        Net net = netService.getNet(dto.netId());
        building.setNet(net);
        building.setName(dto.name());
        building.setDescription(dto.description());
        building.setAddress(dto.address());
        return building;
    }
}
