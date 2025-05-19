package at.qe.skeleton.dtos;

import java.util.List;

public record BuildingDTO(
        Long id,
        String address,
        List<RoomDTO> rooms
) {
}
