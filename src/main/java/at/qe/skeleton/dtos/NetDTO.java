package at.qe.skeleton.dtos;


public record NetDTO(
        Long id,
        String name,
        ModeConfigDTO modeConfig,
        CurrentModeConfigDTO currentModeConfig
) {}
