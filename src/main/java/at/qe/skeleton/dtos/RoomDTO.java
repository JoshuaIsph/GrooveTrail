package at.qe.skeleton.dtos;

import java.time.LocalDateTime;


public record RoomDTO(
        Long id,
        boolean nightModeEnabled,
        LocalDateTime nightStartTime,
        LocalDateTime nightEndTime
        ) {}
