package at.qe.skeleton.dtos;

public record SongResponseDTO(
        Long id,
        String name,
        String artist,
        double duration,
        String path
) {}
