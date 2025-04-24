package at.qe.skeleton.dtos;

import jakarta.validation.constraints.NotNull;

public record SongReferenceDTO(
        @NotNull Long songId
) {}
