package at.qe.skeleton.services;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.SongRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class PlaylistService {
    private final PlaylistRepository playlistRepository;
    private final SongRepository songRepository;

    public PlaylistService(PlaylistRepository playlistRepository, SongRepository songRepository) {
        this.playlistRepository = playlistRepository;
        this.songRepository = songRepository;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
    public Optional<Playlist> getPlaylist(long id) {
        return playlistRepository.findById(id);
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
    public List<Playlist> getAllPlaylists() {
        return playlistRepository.findAll();
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Playlist savePlaylist(Playlist playlist) {
        return playlistRepository.save(playlist);
    }

    public Playlist addSongToPlaylist(Long playlistId, Long songId) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Playlist not found"));

        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Song not found"));

        song.setPlaylist(playlist);
        songRepository.save(song);

        if (!playlist.getSongs().contains(song)) {
            playlist.getSongs().add(song);
        }

        return playlistRepository.save(playlist);
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Playlist removeSongFromPlaylist(Long playlistId, Long songId) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Playlist not found"));

        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Song not found"));

        if (!playlist.getSongs().contains(song)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Song is not in the playlist");
        }

        playlist.getSongs().remove(song);
        song.setPlaylist(null);
        songRepository.save(song);

        return playlistRepository.save(playlist);
    }


    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public void deletePlaylist(Long id) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Net with ID " + id + " not found"));

        playlistRepository.delete(playlist);
    }
}
