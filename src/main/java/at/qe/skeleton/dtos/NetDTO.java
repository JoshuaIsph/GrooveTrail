package at.qe.skeleton.dtos;


import java.time.LocalDateTime;

public record NetDTO(
        Long id,
        String name,
        ModeConfigDTO modeConfig,
        PlaylistDTO defaultPlaylist,
        PlaylistDTO currentPlaylist,
        boolean isPlaying,
        Long currentSongId,
        LocalDateTime startTimeStamp,
        LocalDateTime stopTimeStamp
) {}
