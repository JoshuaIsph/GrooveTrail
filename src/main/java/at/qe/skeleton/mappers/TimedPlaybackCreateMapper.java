package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.TimedPlaybackCreateDTO;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.TimedPlayback;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TimedPlaybackCreateMapper implements DTOMapper<TimedPlayback, TimedPlaybackCreateDTO> {

	private final PlaylistService playlistService;
	private final NetService netService;

	@Autowired
	public TimedPlaybackCreateMapper(PlaylistService playlistService, NetService netService) {
		this.playlistService = playlistService;
		this.netService = netService;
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
		if (dto.netId() == null) {
			throw new InvalidEntityException("Net ID must not be null for TimedPlaybackCreateDTO");
		}
		timedPlayback.setNet(netService.getNet(dto.netId()));
		timedPlayback.setName(dto.name());
		timedPlayback.setStartTime(dto.startTime());
		timedPlayback.setEndTime(dto.endTime());
		timedPlayback.setPlaylist(playlist);

		return timedPlayback;
	}
}