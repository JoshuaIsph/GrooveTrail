package at.qe.skeleton.dtos;

import jakarta.validation.constraints.NotBlank;

import java.sql.Timestamp;

public record ClusterTimedCreateDTO(
        @NotBlank String name,
        @NotBlank  Long netId,
        @NotBlank Long playlistId,
        @NotBlank Timestamp startTime,
        @NotBlank Timestamp endTime,
        @NotBlank Long timedPlaylistId
        ) implements ClusterCreateDTO {}