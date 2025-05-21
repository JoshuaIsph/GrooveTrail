package at.qe.skeleton.dtos;

public record SensorStationDTO(
        Long id,
        String macAddress,
        Long raspberryId,
        Long roomId
) {}
