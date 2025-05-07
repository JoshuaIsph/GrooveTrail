package at.qe.skeleton.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ClusterBaseCreateDTO(
        @NotBlank String name,
        @NotNull Long netId,
        @NotNull Long playlistId) implements ClusterCreateDTO {
}
