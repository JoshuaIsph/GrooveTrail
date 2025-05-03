package at.qe.skeleton.dtos;

import java.util.List;

public record BuildingResponseDTO(
        Long id,
        String address,
        List<RoomDTO> rooms
) {
}
