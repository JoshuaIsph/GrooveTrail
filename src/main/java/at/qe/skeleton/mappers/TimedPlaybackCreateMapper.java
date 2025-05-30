package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.TimedPlaybackCreateDTO;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.TimedPlayback;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Mapper for converting between TimedPlayback entities and
 * TimedPlaybackCreateDTO objects.
 * This mapper specifically handles the creation flow where a new TimedPlayback
 * entity
 * is created from input data.
 */
@Service
public class TimedPlaybackCreateMapper implements DTOMapper<TimedPlayback, TimedPlaybackCreateDTO> {

	private final PlaylistService playlistService;
	private final NetService netService;

	/**
	 * Creates a new TimedPlaybackCreateMapper with the required services.
	 *
	 * @param playlistService Service to retrieve Playlist entities
	 * @param netService      Service to retrieve Net entities
	 */
	@Autowired
	public TimedPlaybackCreateMapper(PlaylistService playlistService, NetService netService) {
		this.playlistService = playlistService;
		this.netService = netService;
	}

	/**
	 * Converts a TimedPlayback entity to a TimedPlaybackCreateDTO.
	 * This operation is not supported in the current implementation as it's
	 * only intended for entity creation flow.
	 *
	 * @param entity The TimedPlayback entity
	 * @return Never returns as this operation is not supported
	 * @throws UnsupportedOperationException Always thrown since this operation is
	 *                                       not supported
	 */
	@Override
	public TimedPlaybackCreateDTO mapTo(TimedPlayback entity) {
		throw new UnsupportedOperationException("Not supported yet.");
	}

	/**
	 * Converts a TimedPlaybackCreateDTO to a new TimedPlayback entity.
	 * Creates a new entity and populates it with data from the DTO.
	 *
	 * @param dto The TimedPlaybackCreateDTO containing creation data
	 * @return A new TimedPlayback entity populated with the DTO data
	 * @throws InvalidEntityException If the netId in the DTO is null
	 */
	@Override
	public TimedPlayback mapFrom(TimedPlaybackCreateDTO dto) {
		TimedPlayback timedPlayback = new TimedPlayback();

		Playlist playlist = playlistService.getPlaylist(dto.playlistId());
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