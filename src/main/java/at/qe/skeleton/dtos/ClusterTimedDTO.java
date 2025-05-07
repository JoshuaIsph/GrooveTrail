package at.qe.skeleton.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.sql.Timestamp;
import java.util.Set;

public record ClusterTimedDTO(
                @NotNull Long id,
                @NotBlank String name,
                @NotNull Long netId,
                @NotNull Long playlistId,
                Set<Long> rasperryIds,
                @NotNull Timestamp startTime,
                @NotNull Timestamp endTime,
                @NotNull Long timedPlaylistId) implements ClusterDTO {
}
