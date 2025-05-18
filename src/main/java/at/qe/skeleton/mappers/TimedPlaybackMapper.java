package at.qe.skeleton.mappers;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.TimedPlayback;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.TimedPlaybackService;
import at.qe.skeleton.dtos.TimedPlaybackDTO;
import at.qe.skeleton.exceptions.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TimedPlaybackMapper implements DTOMapper<TimedPlayback, TimedPlaybackDTO> {

    private final PlaylistService playlistService;
    private final TimedPlaybackService timedPlaybackService;

    @Autowired
    public TimedPlaybackMapper(PlaylistService playlistService, TimedPlaybackService timedPlaybackService) {
        this.timedPlaybackService = timedPlaybackService;
        this.playlistService = playlistService;
    }

    @Override
    public TimedPlaybackDTO mapTo(TimedPlayback entity) {
        return new TimedPlaybackDTO(
                entity.getId(),
                entity.getName(),
                entity.getStartTime(),
                entity.getEndTime(),
                entity.getPlaylist().getId());

    }

    @Override
    public TimedPlayback mapFrom(TimedPlaybackDTO dto) {
        TimedPlayback timedPlayback = timedPlaybackService.getTimedPlayback(dto.id())
                .orElseThrow(() -> new EntityNotFoundException("TimedPlayback not found"));

        Playlist playlist = playlistService.getPlaylist(dto.playlistId())
                .orElseThrow(() -> new EntityNotFoundException("Playlist not found"));
        timedPlayback.setName(dto.name());
        timedPlayback.setStartTime(dto.startTime());
        timedPlayback.setEndTime(dto.endTime());
        timedPlayback.setPlaylist(playlist);
        return timedPlayback;
    }
}
