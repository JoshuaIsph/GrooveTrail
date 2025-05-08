package at.qe.skeleton.services;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.SongRepository;
import at.qe.skeleton.repositories.UserxRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;
import java.util.Optional;


@Service
public class SongService {

    private final SongRepository songRepository;
    private final PlaylistRepository playlistRepository;
    private final UserxRepository userxRepository;

    @Autowired
    public SongService(SongRepository songRepository,
                       PlaylistRepository playlistRepository,
                       UserxRepository userxRepository) {
        this.songRepository = songRepository;
        this.playlistRepository = playlistRepository;
        this.userxRepository = userxRepository;
    }

    public Resource getSongFile(Long id) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Song not found with id: " + id));
        String filePath = song.getPath();
        if (filePath == null) {
            throw new EntityNotFoundException("Song with ID " + id + " has no file path set");
        }
        return new ClassPathResource(filePath);
    }


    public Optional<Song> loadSong(Long id) {
        return songRepository.findById(id);
    }

    public List<Song> getAllSongs() {
        return songRepository.findAll();
    }

    public void deleteSong(Song song) {
        Optional<Song> songOpt = songRepository.findById(song.getId());
        songOpt.ifPresent(s -> songRepository.delete(s));
    }

    public void addSongsToPlaylist(Long playlistId, Long userId, List<Long> songIds) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new EntityNotFoundException("Playlist not found with id: " + playlistId));

        List<Song> songs = songIds.stream().map(songId -> songRepository.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Song not found with id: " + songId)))
                .toList();

        playlist.getSongs().addAll(songs);
        playlistRepository.save(playlist);
    }

    public void removeSongsFromPlaylist(Long playlistId, Long userId, List<Long> songIds) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new EntityNotFoundException("Playlist not found with id: " + playlistId));

        List<Song> songsToRemove = songIds.stream().map(songId -> songRepository.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Song not found with id: " + songId)))
                .toList();

        playlist.getSongs().removeAll(songsToRemove);
        playlistRepository.save(playlist);
    }

    public void addFavouriteSongs(Long userId, List<Long> songIds) {
        List<Song> songs = songIds.stream().map(songId -> songRepository.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Song not found with id: " + songId)))
                .toList();

        Userx userx = userxRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));

        userx.getFavoriteSongs().addAll(songs);
        userxRepository.save(userx);
    }

    public void removeFavouriteSongs(Long userId, List<Long> songIds) {
        List<Song> songs = songIds.stream().map(songId -> songRepository.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Song not found with id: " + songId)))
                .toList();

        Userx userx = userxRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));

        userx.getFavoriteSongs().removeAll(songs);
        userxRepository.save(userx);
    }





}
