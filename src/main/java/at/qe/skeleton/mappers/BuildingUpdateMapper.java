package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.BuildingCreateDTO;
import at.qe.skeleton.model.Building;
import org.springframework.stereotype.Service;

@Service
public class BuildingUpdateMapper {
    public Building update(Building existing, BuildingCreateDTO dto) {
        existing.setAddress(dto.address());
        return existing;
    }
}
