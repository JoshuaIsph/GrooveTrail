package at.qe.skeleton.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NetCreateDTO(
        @NotBlank String name,
        @NotNull Long defaultPlaylistId
) {}

