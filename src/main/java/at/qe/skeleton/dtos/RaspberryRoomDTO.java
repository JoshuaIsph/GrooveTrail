package at.qe.skeleton.dtos;

public record RaspberryRoomDTO(
        Long id,
        Long buildingId,
        String sensorStationMacAddress,
        String name,
        String description,
        ModeConfigDTO modeConfig
) {}
