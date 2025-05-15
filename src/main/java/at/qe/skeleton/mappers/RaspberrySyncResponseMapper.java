package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RaspberrySyncResponseDTO;
import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.model.Cluster;
import org.springframework.stereotype.Service;

@Service
public class RaspberrySyncResponseMapper {

    private final PlaylistMapper playlistResponseMapper;

    public RaspberrySyncResponseMapper(PlaylistMapper playlistResponseMapper) {
        this.playlistResponseMapper = playlistResponseMapper;
    }

    public RaspberrySyncResponseDTO mapTo(Cluster cluster) {
        if (cluster == null) {
            return null;
        }

        PlaylistDTO defaultPlaylist = playlistResponseMapper.mapTo(cluster.getDefaultPlaylist());
        PlaylistDTO currentPlaylist = playlistResponseMapper.mapTo(cluster.getCurrentPlaylist());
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
