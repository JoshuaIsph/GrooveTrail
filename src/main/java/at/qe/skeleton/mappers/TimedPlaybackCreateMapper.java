package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.TimedPlaybackCreateDTO;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.TimedPlayback;
import at.qe.skeleton.services.PlaylistService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TimedPlaybackCreateMapper implements DTOMapper<TimedPlayback, TimedPlaybackCreateDTO> {

	private final PlaylistService playlistService;

	@Autowired
	public TimedPlaybackCreateMapper(PlaylistService playlistService) {
		this.playlistService = playlistService;
	}

	@Override
	public TimedPlaybackCreateDTO mapTo(TimedPlayback entity) {
		throw new UnsupportedOperationException("Not supported yet.");
	}

	@Override
	public TimedPlayback mapFrom(TimedPlaybackCreateDTO dto) {
		TimedPlayback timedPlayback = new TimedPlayback();

		Playlist playlist = playlistService.getPlaylist(dto.playlistId())
				.orElseThrow(() -> new EntityNotFoundException(
						"Playlist with ID " + dto.playlistId() + " not found"));

		timedPlayback.setName(dto.name());
		timedPlayback.setStartTime(dto.startTime());
		timedPlayback.setEndTime(dto.endTime());
		timedPlayback.setPlaylist(playlist);

		return timedPlayback;
	}
}