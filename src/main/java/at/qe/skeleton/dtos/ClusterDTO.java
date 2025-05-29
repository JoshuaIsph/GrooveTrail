package at.qe.skeleton.dtos;

import java.util.Set;

public record ClusterDTO(
		Long id,
		String name,
		Long netId,
		PlaylistDTO defaultPlaylist,
		PlaylistDTO currentPlaylist,
		Set<Long> raspberryIds,
		ModeConfigDTO modeConfig,
		boolean isPlaying) {
}