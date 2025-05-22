package at.qe.skeleton.mappers;

import at.qe.skeleton.model.Net;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.TimedPlayback;
import at.qe.skeleton.services.NetService;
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
    private final NetService netService;

    @Autowired
    public TimedPlaybackMapper(PlaylistService playlistService, TimedPlaybackService timedPlaybackService, NetService netService) {
        this.timedPlaybackService = timedPlaybackService;
        this.playlistService = playlistService;
        this.netService = netService;
    }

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

    @Override
    public TimedPlayback mapFrom(TimedPlaybackDTO dto) {
        TimedPlayback timedPlayback = timedPlaybackService.getTimedPlayback(dto.id());

        Playlist playlist = playlistService.getPlaylist(dto.playlistId());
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
