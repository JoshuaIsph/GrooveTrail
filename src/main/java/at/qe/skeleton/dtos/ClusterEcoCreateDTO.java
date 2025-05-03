package at.qe.skeleton.dtos;

import jakarta.validation.constraints.NotBlank;

public record ClusterEcoCreateDTO(
    @NotBlank String name,
    @NotBlank  Long netId,
    @NotBlank Long playlistId,
    @NotBlank int timeoutDuration
) implements ClusterCreateDTO {}