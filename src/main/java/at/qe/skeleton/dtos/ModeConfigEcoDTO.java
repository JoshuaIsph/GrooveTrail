package at.qe.skeleton.dtos;

// has a ModeType mode field in JSON because of Jackson deserialization of ModeConfigDTO
public record ModeConfigEcoDTO(
        Integer timeout
) implements ModeConfigDTO {}

