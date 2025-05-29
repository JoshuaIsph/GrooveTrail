package at.qe.skeleton.dtos;

import java.time.LocalTime;
import java.util.List;

public record ModeConfigDTO(
                Integer timeout,
                Boolean eco,
                Boolean nightMode,
                LocalTime nightStartTime,
                LocalTime nightEndTime,
                List<TimedPlaybackDTO> assignedTimedPlaybacks
) {}
