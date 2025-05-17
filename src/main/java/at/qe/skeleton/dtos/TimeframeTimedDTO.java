package at.qe.skeleton.dtos;

import at.qe.skeleton.model.ModeType;

import java.time.LocalTime;

public record TimeframeTimedDTO(
        Long id,
        String name,
        LocalTime startTime,
        LocalTime endTime
) implements CurrentModeConfigDTO, TimeframeDTO {
    @Override
    public ModeType mode() {
        return ModeType.TIMED;
    }
}
