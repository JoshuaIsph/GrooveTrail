package at.qe.skeleton.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.sql.Timestamp;

public record NetTimedCreateDTO(
        @NotBlank String name,
        @NotNull Timestamp startTime,
        @NotNull Timestamp endTime,
        String playlist
) implements NetCreateDTO {}
