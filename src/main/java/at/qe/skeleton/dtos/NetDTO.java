package at.qe.skeleton.dtos;

import at.qe.skeleton.model.ModeType;

public record NetDTO(
        Long id,
        String name,
        ModeConfigDTO modeConfig
) {}
