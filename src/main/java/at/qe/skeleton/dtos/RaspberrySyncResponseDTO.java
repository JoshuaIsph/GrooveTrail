package at.qe.skeleton.dtos;

public record RaspberrySyncResponseDTO(
        Long clusterId,
        String clusterMode,
        String timedPlayback,
        PlaylistResponseDTO defaultPlaylist,
        PlaylistResponseDTO currentPlaylist
) {
}
