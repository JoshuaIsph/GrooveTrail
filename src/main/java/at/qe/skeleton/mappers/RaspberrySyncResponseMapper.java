package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RaspberrySyncResponseDTO;
import at.qe.skeleton.dtos.PlaylistResponseDTO;
import at.qe.skeleton.model.Cluster;
import org.springframework.stereotype.Service;

@Service
public class RaspberrySyncResponseMapper {

    private final PlaylistResponseMapper playlistResponseMapper;

    public RaspberrySyncResponseMapper(PlaylistResponseMapper playlistResponseMapper) {
        this.playlistResponseMapper = playlistResponseMapper;
    }

    public RaspberrySyncResponseDTO mapTo(Cluster cluster) {
        if (cluster == null) {
            return null;
        }

        PlaylistResponseDTO defaultPlaylist = playlistResponseMapper.mapTo(cluster.getDefaultPlaylist());
        PlaylistResponseDTO currentPlaylist = playlistResponseMapper.mapTo(cluster.getCurrentPlaylist());
        // figure out modes and timed playback in cluster service
        return new RaspberrySyncResponseDTO(
                cluster.getId(),
                null,
                null,
                defaultPlaylist,
                currentPlaylist
        );
    }
}
