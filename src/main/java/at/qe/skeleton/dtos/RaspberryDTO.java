package at.qe.skeleton.dtos;

import java.util.List;

public record RaspberryDTO(
        Long id,
        Long clusterId,
        String ipAddress,
        List<SensorStationDTO> sensorstation
) {}
