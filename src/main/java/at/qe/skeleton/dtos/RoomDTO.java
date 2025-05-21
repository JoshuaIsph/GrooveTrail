package at.qe.skeleton.dtos;

public record RoomDTO(
        Long id,
        Long buildingId,
        String name,
        String description,
        ModeConfigDTO modeConfig
        ) {}
