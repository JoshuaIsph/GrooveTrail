package at.qe.skeleton.mappers;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.TimedPlayback;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.TimedPlaybackService;
import at.qe.skeleton.dtos.TimedPlaybackDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Mapper for converting between TimedPlayback entities and DTOs.
 * Handles the conversion in both directions while maintaining data consistency.
 */
@Service
public class TimedPlaybackMapper implements DTOMapper<TimedPlayback, TimedPlaybackDTO> {

    private final PlaylistService playlistService;
    private final TimedPlaybackService timedPlaybackService;
    private final NetService netService;

    /**
     * Creates a new TimedPlaybackMapper with required services for entity
     * retrieval.
     *
     * @param playlistService      Service to retrieve Playlist entities
     * @param timedPlaybackService Service to retrieve TimedPlayback entities
     * @param netService           Service to retrieve Net entities
     */
    @Autowired
    public TimedPlaybackMapper(PlaylistService playlistService, TimedPlaybackService timedPlaybackService,
            NetService netService) {
        this.timedPlaybackService = timedPlaybackService;
        this.playlistService = playlistService;
        this.netService = netService;
    }

    /**
     * Converts a TimedPlayback entity to its corresponding DTO representation.
     *
     * @param entity The TimedPlayback entity to convert
     * @return A TimedPlaybackDTO containing the entity's data
     */
    @Override
    public TimedPlaybackDTO mapTo(TimedPlayback entity) {
        return new TimedPlaybackDTO(
                entity.getId(),
                entity.getNet().getId(),
                entity.getName(),
                entity.getStartTime(),
                entity.getEndTime(),
                entity.getPlaylist().getId());
    }

    /**
     * Converts a TimedPlaybackDTO to its corresponding entity representation.
     * If the DTO has an ID, it loads the existing entity and updates its fields.
     *
     * @param dto The TimedPlaybackDTO to convert
     * @return The populated TimedPlayback entity
     */
    @Override
    public TimedPlayback mapFrom(TimedPlaybackDTO dto) {
        TimedPlayback timedPlayback = timedPlaybackService.getTimedPlayback(dto.id());

        Playlist playlist = playlistService.getPlaylist(dto.playlistId());

        // Handle the case where netId is not provided but we have an existing entity
        Long netId = dto.netId();
        if (dto.netId() == null && timedPlayback.getId() != null) {
            netId = timedPlaybackService.getTimedPlayback(dto.id()).getNet().getId();
        }

        timedPlayback.setNet(netService.getNet(netId));
        timedPlayback.setName(dto.name());
        timedPlayback.setStartTime(dto.startTime());
        timedPlayback.setEndTime(dto.endTime());
        timedPlayback.setPlaylist(playlist);

        return timedPlayback;
    }
}