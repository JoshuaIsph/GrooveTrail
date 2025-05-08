package at.qe.skeleton.dtos;

import jakarta.validation.constraints.NotBlank;

public record NetDefaultCreateDTO(
        @NotBlank String name
) implements NetCreateDTO {}
