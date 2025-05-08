package at.qe.skeleton.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.sql.Timestamp;

public record ClusterTimedCreateDTO(
                @NotBlank String name,
                @NotNull Long netId,
                @NotNull Long playlistId,
                @NotNull Timestamp startTime,
                @NotNull Timestamp endTime,
                @NotNull Long timedPlaylistId) implements ClusterCreateDTO {
}