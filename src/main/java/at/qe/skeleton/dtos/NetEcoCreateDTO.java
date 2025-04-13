package at.qe.skeleton.dtos;

import jakarta.validation.constraints.NotBlank;

public record NetEcoCreateDTO(
        @NotBlank String name,
        long timeout
) implements NetCreateDTO {}
