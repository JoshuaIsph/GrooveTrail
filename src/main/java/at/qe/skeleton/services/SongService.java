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

import java.util.List;
import java.util.Optional;

/**
 * Service for accessing and manipulating song data.
 * This service provides functionality to manage songs, including
 * adding/removing
 * songs from playlists and managing user favorite songs.
 */
@Service
public class SongService {

    private final SongRepository songRepository;
    private final PlaylistRepository playlistRepository;
    private final UserxRepository userxRepository;

    /**
     * Creates a new SongService with the necessary repositories.
     *
     * @param songRepository     Repository for Song entities
     * @param playlistRepository Repository for Playlist entities
     * @param userxRepository    Repository for User entities
     */
    @Autowired
    public SongService(SongRepository songRepository,
            PlaylistRepository playlistRepository,
            UserxRepository userxRepository) {
        this.songRepository = songRepository;
        this.playlistRepository = playlistRepository;
        this.userxRepository = userxRepository;
    }

    /**
     * Retrieves a song file as a Resource by song ID.
     *
     * @param id The ID of the song to retrieve
     * @return An Optional containing the song resource if found, empty otherwise
     */
    public Optional<Resource> getSongFile(Long id) {
        return songRepository.findById(id)
                .map(Song::getPath)
                .map(ClassPathResource::new);
    }

    /**
     * Loads a song by its ID.
     *
     * @param id The ID of the song to load
     * @return An Optional containing the song if found, empty otherwise
     */
    public Optional<Song> loadSong(Long id) {
        return songRepository.findById(id);
    }

    /**
     * Retrieves all songs in the system.
     *
     * @return A list of all songs
     */
    public List<Song> getAllSongs() {
        return songRepository.findAll();
    }

    /**
     * Deletes a song from the system.
     *
     * @param song The song to delete
     */
    public void deleteSong(Song song) {
        Optional<Song> songOpt = songRepository.findById(song.getId());
        songOpt.ifPresent(s -> songRepository.delete(s));
    }

    /**
     * Adds multiple songs to a playlist.
     *
     * @param playlistId The ID of the playlist to add songs to
     * @param userId     The ID of the user performing the operation
     * @param songIds    List of song IDs to add to the playlist
     * @throws EntityNotFoundException if the playlist or any song is not found
     */
    public void addSongsToPlaylist(Long playlistId, Long userId, List<Long> songIds) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new EntityNotFoundException("Playlist not found with id: " + playlistId));

        List<Song> songs = songIds.stream().map(songId -> songRepository.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Song not found with id: " + songId)))
                .toList();

        playlist.getSongs().addAll(songs);
        playlistRepository.save(playlist);
    }

    /**
     * Removes multiple songs from a playlist.
     *
     * @param playlistId The ID of the playlist to remove songs from
     * @param userId     The ID of the user performing the operation
     * @param songIds    List of song IDs to remove from the playlist
     * @throws EntityNotFoundException if the playlist or any song is not found
     */
    public void removeSongsFromPlaylist(Long playlistId, Long userId, List<Long> songIds) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new EntityNotFoundException("Playlist not found with id: " + playlistId));

        List<Song> songsToRemove = songIds.stream().map(songId -> songRepository.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Song not found with id: " + songId)))
                .toList();

        playlist.getSongs().removeAll(songsToRemove);
        playlistRepository.save(playlist);
    }

    /**
     * Adds songs to a user's favorites.
     *
     * @param userId  The ID of the user
     * @param songIds List of song IDs to add to favorites
     * @throws EntityNotFoundException if the user or any song is not found
     */
    public void addFavouriteSongs(Long userId, List<Long> songIds) {
        List<Song> songs = songIds.stream().map(songId -> songRepository.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Song not found with id: " + songId)))
                .toList();

        Userx userx = userxRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));

        userx.getFavoriteSongs().addAll(songs);
        userxRepository.save(userx);
    }

    /**
     * Removes songs from a user's favorites.
     *
     * @param userId  The ID of the user
     * @param songIds List of song IDs to remove from favorites
     * @throws EntityNotFoundException if the user or any song is not found
     */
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