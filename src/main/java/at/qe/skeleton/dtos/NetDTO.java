package at.qe.skeleton.dtos;


public record NetDTO(
        Long id,
        String name,
        ModeConfigDTO modeConfig,
        PlaylistDTO defaultPlaylist,
        PlaylistDTO currentPlaylist,
        boolean isPlaying
) {}
