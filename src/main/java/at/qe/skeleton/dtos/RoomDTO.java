package at.qe.skeleton.dtos;

import java.time.LocalTime;


public record RoomDTO(
        Long id,
        String name,
        String description,
        ModeConfigDTO modeConfig
        ) {}
