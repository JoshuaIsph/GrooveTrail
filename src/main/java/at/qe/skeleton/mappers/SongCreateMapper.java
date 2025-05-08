package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SongCreateDTO;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.UserxRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Mapping between SongCreateDTO and Song.
 */
@Service
public class SongCreateMapper implements DTOMapper<Song, SongCreateDTO> {

    private final PlaylistRepository playlistRepository;
    private final UserxRepository userxRepository;

    @Autowired
    public SongCreateMapper(PlaylistRepository playlistRepository, UserxRepository userxRepository) {
        this.playlistRepository = playlistRepository;
        this.userxRepository = userxRepository;
    }

    @Override
    public SongCreateDTO mapTo(Song entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Song mapFrom(SongCreateDTO dto) {
        Song song = new Song();
        song.setName(dto.title());
        song.setArtist(dto.artist());
        song.setDuration(dto.duration());
        song.setPath(dto.path());

        // Set playlist relationship
        if (dto.playlistId() != null) {
            Playlist playlist = playlistRepository.findById(dto.playlistId())
                .orElseThrow(() -> new EntityNotFoundException("Playlist not found with id: " + dto.playlistId()));
            song.setPlaylist(playlist);
        }

        // Set user relationship
        if (dto.userId() != null) {
            Userx userx = userxRepository.findById(dto.userId())
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + dto.userId()));
            song.setUserx(userx);
        }

        return song;
    }
}
