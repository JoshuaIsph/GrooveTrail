package at.qe.skeleton.dtos;

import jakarta.validation.constraints.NotBlank;

import java.sql.Timestamp;
import java.util.Set;

public record ClusterTimedDTO(
        @NotBlank Long id,
        @NotBlank String name,
        @NotBlank  Long netId,
        @NotBlank Long playlistId,
        Set<Long> rasperryIds,
        @NotBlank Timestamp startTime,
        @NotBlank Timestamp endTime,
        @NotBlank Long timedPlaylistId
) implements ClusterDTO {
}
