package at.qe.skeleton.dtos;

/**
 * Reduced data transfer object for the Song Entity in the create endpoint.
 */
public record SongCreateDTO(
    String title,
    String artist,
    Double duration,
    String path,
    Long playlistId,
    Long userId
) {}
