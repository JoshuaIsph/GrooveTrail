package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;

public record TimedPlaybackDTO(
		Long id,
		Long netId,
		String name,
		@Schema(implementation = at.qe.skeleton.dtos.LocalTime.class)
		LocalTime startTime,
		@Schema(implementation = at.qe.skeleton.dtos.LocalTime.class)
		LocalTime endTime,
		Long playlistId) {

}
