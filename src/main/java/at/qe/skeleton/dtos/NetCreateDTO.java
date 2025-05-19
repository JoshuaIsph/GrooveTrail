package at.qe.skeleton.dtos;

import jakarta.validation.constraints.NotBlank;

public record NetCreateDTO(
        @NotBlank String name
) {}

