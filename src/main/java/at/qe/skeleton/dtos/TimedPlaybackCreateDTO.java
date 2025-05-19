package at.qe.skeleton.dtos;

import java.time.LocalTime;

public record TimedPlaybackCreateDTO(
		String name,
		LocalTime startTime,
		LocalTime endTime,
		Long playlistId) {
}