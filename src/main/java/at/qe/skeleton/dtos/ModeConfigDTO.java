package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;
import java.util.List;

public record ModeConfigDTO(
                Integer timeout,
                Boolean eco,
                Boolean nightMode,
                @Schema(implementation = at.qe.skeleton.dtos.LocalTime.class)
                LocalTime nightStartTime,
                @Schema(implementation = at.qe.skeleton.dtos.LocalTime.class)
                LocalTime nightEndTime,
                List<TimedPlaybackDTO> assignedTimedPlaybacks
) {}
