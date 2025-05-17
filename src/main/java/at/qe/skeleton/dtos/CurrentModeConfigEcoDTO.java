package at.qe.skeleton.dtos;

import at.qe.skeleton.model.ModeType;

// has a ModeType mode field in JSON because of Jackson deserialization of ModeConfigDTO
public record CurrentModeConfigEcoDTO(
        Integer timeout
) implements CurrentModeConfigDTO {
    @Override
    public ModeType mode() {
        return ModeType.ECO;
    }
}

