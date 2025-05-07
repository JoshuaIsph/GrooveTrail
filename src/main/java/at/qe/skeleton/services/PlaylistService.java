package at.qe.skeleton.services;

import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.SongRepository;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PlaylistService {
    private final UserxService userxService;
    private final PlaylistRepository playlistRepository;
    private final SongRepository songRepository;
    private final ClusterService clusterService;
    private final RaspberryService raspberryService;

    public PlaylistService(UserxService userxService, PlaylistRepository playlistRepository,
                           SongRepository songRepository, RaspberryService raspberryService, ClusterService clusterService) {
        this.userxService = userxService;
        this.playlistRepository = playlistRepository;
        this.songRepository = songRepository;
        this.clusterService = clusterService;
        this.raspberryService = raspberryService;
    }

    @PreAuthorize("hasAuthority('NET_USER') or hasAuthority('NET_ADMIN')")
    public Optional<Playlist> getPlaylist(Long id) {
        Optional<Playlist> playlistOpt = playlistRepository.findById(id);
        playlistOpt.ifPresent(this::checkAccess);
        return playlistOpt;
    }

    @PreAuthorize("hasAuthority('NET_USER') or hasAuthority('NET_ADMIN')")
    public List<Playlist> getAllPlaylists() {
        Userx currentUser = userxService.getAuthenticatedUser();
        return playlistRepository.findAll().stream()
                .filter(p -> p.getState() == State.PUBLIC ||
                        (p.getOwner() != null && p.getOwner().getId().equals(currentUser.getId())))
                .toList();
    }

    @PreAuthorize("hasAuthority('NET_USER') or hasAuthority('NET_ADMIN')")
    public Playlist savePlaylist(Playlist playlist) {
        if (playlist.isNew()) {
            Userx currentUser = userxService.getAuthenticatedUser();
            if (currentUser == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "You are not logged in");
            }
            playlist.setOwner(currentUser);
        } else {
            checkOwner(playlist);
        }
        return playlistRepository.save(playlist);
    }

    @PreAuthorize("hasAuthority('NET_USER') or hasAuthority('NET_ADMIN')")
    public Playlist addSongToPlaylist(Long playlistId, Long songId) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Playlist not found"));

        checkOwner(playlist);

        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Song not found"));

        song.setPlaylist(playlist);
        songRepository.save(song);

        if (!playlist.getSongs().contains(song)) {
            playlist.getSongs().add(song);
        }

        raspberryService.notifyPlaylistChange(playlistId, "/addSong/" + songId);

        return playlistRepository.save(playlist);
    }

    @PreAuthorize("hasAuthority('NET_USER') or hasAuthority('NET_ADMIN')")
    public Playlist removeSongFromPlaylist(Long playlistId, Long songId) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Playlist not found"));

        checkOwner(playlist);
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Song not found"));

        if (!playlist.getSongs().contains(song)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Song is not in the playlist");
        }

        playlist.getSongs().remove(song);
        song.setPlaylist(null);
        songRepository.save(song);

        raspberryService.notifyPlaylistChange(playlistId, "/deleteSong/" + songId);

        return playlistRepository.save(playlist);
    }

    @PreAuthorize("hasAuthority('NET_USER') or hasAuthority('NET_ADMIN')")
    public void deletePlaylist(Long id) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Playlist with ID " + id + " not found"));

        checkOwner(playlist);
        raspberryService.notifyPlaylistChange(id, "/delete");
        playlistRepository.delete(playlist);
    }

    private void checkOwner(Playlist playlist) {
        if (!playlist.getOwner().getId().equals(userxService.getAuthenticatedUser().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: not your playlist");
        }
    }

    private void checkAccess(Playlist playlist) {
        if (playlist.getState() == State.PRIVATE || playlist.getState() == State.DRAFT) {
            checkOwner(playlist);
        }
    }
}
