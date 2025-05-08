package at.qe.skeleton.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record ClusterEcoDTO(
                @NotNull Long id,
                @NotBlank String name,
                @NotNull Long netId,
                @NotNull Long playlistId,
                Set<Long> rasperryIds,
                @NotNull int timeoutDuration) implements ClusterDTO {
}
