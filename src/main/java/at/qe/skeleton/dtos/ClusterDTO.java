package at.qe.skeleton.dtos;

import java.util.Set;

public record ClusterDTO(
        Long id,
        String name,
        NetDTO net,
        PlaylistDTO defaultPlaylist,
        PlaylistDTO currentPlaylist,
        Set<Long> raspberryIds,
        ModeConfigDTO modeConfig
) {
}