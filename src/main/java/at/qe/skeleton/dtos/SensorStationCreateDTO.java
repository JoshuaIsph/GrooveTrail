package at.qe.skeleton.dtos;

public record SensorStationCreateDTO(
        String macAddress,
        Long raspberryId,
        Long roomId
) {}
