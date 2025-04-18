package at.qe.skeleton.dtos;

import java.sql.Timestamp;

public record NetTimedResponseDTO(
        Long id,
        String name,
        Timestamp startTime,
        Timestamp endTime,
        String playlistName
) implements NetResponseDTO {}

