package at.qe.skeleton.dtos;

import at.qe.skeleton.model.ModeType;

public record ModeConfigDTO(
        ModeType activeMode,
        Integer timeout,
        Long timedTimeframeId,
        Long nightTimeframeId
) {}
