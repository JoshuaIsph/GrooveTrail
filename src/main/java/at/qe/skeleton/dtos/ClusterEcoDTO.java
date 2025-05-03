package at.qe.skeleton.dtos;

import jakarta.validation.constraints.NotBlank;

import java.util.Set;

public record ClusterEcoDTO(
        @NotBlank Long id,
        @NotBlank String name,
        @NotBlank  Long netId,
        @NotBlank Long playlistId,
        Set<Long> rasperryIds,
        @NotBlank int timeoutDuration
) implements ClusterDTO {
}
