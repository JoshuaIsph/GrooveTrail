package at.qe.skeleton.dtos;

import java.time.LocalTime;

public record TimedPlaybackDTO(
		Long id,
		String name,
		LocalTime startTime,
		LocalTime endTime,
		Long playlistId) {

}
