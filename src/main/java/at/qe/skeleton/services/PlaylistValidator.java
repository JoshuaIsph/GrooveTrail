package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.repositories.PlaylistRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PlaylistValidator {

    private final PlaylistRepository playlistRepository;

    public PlaylistValidator(PlaylistRepository playlistRepository) {
        this.playlistRepository = playlistRepository;
    }

    public boolean idExists(Long playlistId) {
        Optional<Playlist> optPlaylist = playlistRepository.findById(playlistId);
        return optPlaylist.isPresent();
    }
}

