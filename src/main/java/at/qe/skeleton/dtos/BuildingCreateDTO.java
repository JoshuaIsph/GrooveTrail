package at.qe.skeleton.dtos;

public record BuildingCreateDTO(
        Long netId,
        String name,
        String description,
        String address
) {
}
