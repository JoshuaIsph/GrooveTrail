package at.qe.skeleton.dtos;

import java.time.LocalTime;

public record TimedPlaybackDTO(
		Long id,
		Long netId,
		String name,
		LocalTime startTime,
		LocalTime endTime,
		Long playlistId) {

}
