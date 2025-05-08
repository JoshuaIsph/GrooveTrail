package at.qe.skeleton.services;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.repositories.PlaylistRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PlaylistLookupService {

    private final PlaylistRepository playlistRepository;

    public PlaylistLookupService(PlaylistRepository playlistRepository) {
        this.playlistRepository = playlistRepository;
    }

    /**
     * Get a Playlist by ID or throw if not found.
     *
     * @param id the playlist ID
     */
    public Optional<Playlist> getPlaylist(Long id) {
        return playlistRepository.findById(id);
    }
}
