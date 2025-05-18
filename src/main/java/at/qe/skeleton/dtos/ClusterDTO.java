package at.qe.skeleton.dtos;

import java.util.Set;

public record ClusterDTO(
		Long id,
		String name,
		Long defaultPlaylistId,
		Long currentPlaylistId,
		Long netId,
		Set<Long> raspberryIds,
		ModeConfigDTO modeConfig,
		CurrentModeConfigDTO currentModeConfig

) {
}
