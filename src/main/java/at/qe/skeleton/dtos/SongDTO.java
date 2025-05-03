package at.qe.skeleton.dtos;

public record SongDTO(
        Long id,
        String title,
        String artist,
        Double duration,
        String path,
        Long playlistId,
        Long userId
) {

}
