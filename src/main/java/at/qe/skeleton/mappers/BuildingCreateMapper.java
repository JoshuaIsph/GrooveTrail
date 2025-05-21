package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.BuildingCreateDTO;
import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.services.NetService;
import org.springframework.stereotype.Service;

@Service
public class BuildingCreateMapper implements DTOMapper<Building, BuildingCreateDTO> {
    private final NetService netService;

    public BuildingCreateMapper(NetService netService) {
        this.netService = netService;
    }

    @Override
    public BuildingCreateDTO mapTo(Building entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Building mapFrom(BuildingCreateDTO dto) {
        Building building = new Building();
        Net net = netService.getNet(dto.netId());
        building.setNet(net);
        building.setName(dto.name());
        building.setDescription(dto.description());
        building.setAddress(dto.address());
        return building;
    }
}
