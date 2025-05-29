package at.qe.skeleton.dtos;

public record RoomDTO(
        Long id,
        Long buildingId,
        Long sensorStationId,
        String name,
        String description,
        ModeConfigDTO modeConfig
        ) {}
