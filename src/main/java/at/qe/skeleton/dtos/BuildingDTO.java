package at.qe.skeleton.dtos;

import java.util.List;

public record BuildingDTO(
        Long id,
        Long netId,
        String name,
        String description,
        String address,
        List<RoomDTO> rooms
) {
}
