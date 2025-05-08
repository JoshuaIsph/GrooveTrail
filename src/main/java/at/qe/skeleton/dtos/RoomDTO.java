package at.qe.skeleton.dtos;

import java.time.LocalTime;


public record RoomDTO(
        Long id,
        boolean nightModeEnabled,
        LocalTime nightStartTime,
        LocalTime nightEndTime
        ) {}
