package at.qe.skeleton.dtos;

public record ClusterCreateDTO(
		String name,
		Long defaultPlaylistId,
		Long netId,
		ModeConfigDTO modeConfig) {
}
