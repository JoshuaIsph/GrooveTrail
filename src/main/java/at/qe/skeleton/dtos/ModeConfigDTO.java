package at.qe.skeleton.dtos;

import java.time.LocalTime;

public record ModeConfigDTO(
                Integer timeout,
                boolean eco,
                boolean nightMode,
                boolean timedPlayback,
                LocalTime nightStartTime,
                LocalTime nightEndTime) {
}
