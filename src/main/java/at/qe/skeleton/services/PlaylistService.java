package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.SongRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
@PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN', 'NET_USER')")
public class PlaylistService {
    private static final Logger log = LoggerFactory.getLogger(PlaylistService.class);
    private final UserxService userxService;
    private final PlaylistRepository playlistRepository;
    private final SongRepository songRepository;
    private final NotificationService notificationService;
    private final ClusterService clusterService;
    private final SongService songService;
    private final NetService netService;
    private final TimedPlaybackService timedPlaybackService;

    public PlaylistService(UserxService userxService, PlaylistRepository playlistRepository,
                           SongRepository songRepository, NotificationService notificationService,
                           ClusterService clusterService, SongService songService, NetService netService, TimedPlaybackService timedPlaybackService) {
        this.userxService = userxService;
        this.playlistRepository = playlistRepository;
        this.songRepository = songRepository;
        this.notificationService = notificationService;
        this.clusterService = clusterService;
        this.songService = songService;
        this.netService = netService;
        this.timedPlaybackService = timedPlaybackService;
    }

    /**
     * Get a specific playlist by its ID
     *
     * @param id the playlist ID
     * @return the playlist
     */
    @PreAuthorize("hasAnyAuthority('NET_USER', 'NET_ADMIN', 'SYSTEM_ADMIN')")
    public Playlist getPlaylist(Long id) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Target playlist with ID " + id + " not found"));
        checkAccess(playlist);
        return playlist;
    }

    /**
     * Get a specific playlist by its ID (without lazyloading of songs)
     *
     * @param id the playlist ID
     * @return the playlist
     */
    private Playlist getPlaylistWithSongs(Long id) {
        Playlist playlist = playlistRepository.findByIdWithSongs(id)
                .orElseThrow(() -> new EntityNotFoundException("Target playlist with ID " + id + " not found"));
        checkAccess(playlist);
        return playlist;
    }

    /**
     * Get all playlists
     *
     * @return list of all playlists
     */
    @PreAuthorize("hasAnyAuthority('NET_USER', 'NET_ADMIN', 'SYSTEM_ADMIN')")
    public List<Playlist> getAllPlaylists() {
        Userx currentUser = userxService.getAuthenticatedUser();
        return playlistRepository.findAll().stream()
                .filter(p -> p.getState() == State.PUBLIC ||
                        (p.getOwner() != null && p.getOwner().getId().equals(currentUser.getId())))
                .toList();
    }

    private boolean isReferencedByEntity(Long playlistId) {
        List<Cluster> clusters = clusterService.getClustersByPlaylistId(playlistId);
        List<Net> nets = netService.getNetsByPlaylistId(playlistId);
        List<TimedPlayback> timedPlaybacks = timedPlaybackService.getTimedPlaybacksByPlaylistId(playlistId);
        return !clusters.isEmpty() || !nets.isEmpty() || !timedPlaybacks.isEmpty();
    }

    /**
     * Get all users with access to a specific playlist
     *
     * @param id the id of the playlist
     * @return all users for public playlist and owner otherwise
     */
    public Collection<Userx> getUsersWithAccessToPlaylist(Long id) {
        Playlist playlist = getPlaylist(id);
        if (playlist.getState() == State.PUBLIC) {
            return userxService.getAllUsers();
        } else {
            return List.of(playlist.getOwner());
        }
    }

    /**
     * Save or update a playlist
     *
     * @param playlist the playlist to save
     * @return the saved playlist
     */
    @PreAuthorize("hasAnyAuthority('NET_USER', 'NET_ADMIN', 'SYSTEM_ADMIN')")
    @Transactional
    public Playlist savePlaylist(Playlist playlist) {
        if (playlist.isNew()) {
            log.debug("Creating new playlist {}", playlist.getName());
            Userx currentUser = userxService.getAuthenticatedUser();
            if (currentUser == null) {
                throw new UnauthorizedAccessException("You are not logged in. Please log in to create a playlist.");
            }
            playlist.setOwner(currentUser);
        } else {
            log.debug("Updating playlist {}", playlist.getId());
            checkOwner(playlist);
        }
        if (playlist.getState() == null) {
            playlist.setState(State.DRAFT);
        }
        validatePlaylist(playlist);
        return playlistRepository.save(playlist);
    }

    /**
     * update a playlist
     *
     * @param id      the playlist ID to update
     * @param updated the updated playlist data. The playlist must not be null.
     * @return the saved playlist
     */
    @PreAuthorize("hasAnyAuthority('NET_USER', 'NET_ADMIN', 'SYSTEM_ADMIN')")
    @Transactional
    public Playlist updatePlaylist(Long id, Playlist updated) {
        if (updated == null) {
            throw new InvalidEntityException("Playlist must not be null");
        }
        Playlist existing = getPlaylist(id);

        checkOwner(existing);

        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setState(updated.getState());
        existing.setSongs(new ArrayList<>(updated.getSongs()));
        Playlist saved = playlistRepository.save(existing);

        notificationService.sendNotification(
                "updated playlist \"" + saved.getName() + "\"",
                getUsersWithAccessToPlaylist(saved.getId()),
                RefetchEntityType.PLAYLIST,
                saved.getId(),
                RefetchActionType.UPDATE);

        return saved;
    }

    /**
     * Add a song to a playlist
     *
     * @param playlistId the playlist ID
     * @param songId     the song ID to add to the playlist. The song must exist.
     * @return the saved playlist
     */
    @PreAuthorize("hasAnyAuthority('NET_USER', 'NET_ADMIN', 'SYSTEM_ADMIN')")
    @Transactional
    public Playlist addSongToPlaylist(Long playlistId, Long songId) {
        Playlist playlist = getPlaylist(playlistId);

        checkOwner(playlist);

        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Target song with ID " + songId + " not found"));

        if (!playlist.getSongs().contains(song)) {
            playlist.getSongs().add(song);
        }

        notificationService.notifyPlaylistChange(playlistId, "/addSong/" + songId,
                clusterService.getClustersByPlaylistId(playlistId));
        notificationService.sendNotification(
                "added song \"" + song.getName() + "\" to playlist \"" + playlist.getName() + "\"",
                getUsersWithAccessToPlaylist(playlistId),
                RefetchEntityType.PLAYLIST,
                playlistId,
                RefetchActionType.UPDATE);

        return playlistRepository.save(playlist);
    }

    /**
     * Remove a song from a playlist
     *
     * @param playlistId the playlist ID
     * @param songId     the song ID to remove from the playlist. The song must
     *                   exist and be in the playlist to be removed.
     * @return the saved playlist
     */
    @PreAuthorize("hasAnyAuthority('NET_USER', 'NET_ADMIN', 'SYSTEM_ADMIN')")
    @Transactional
    public Playlist removeSongFromPlaylist(Long playlistId, Long songId) {
        Playlist playlist = getPlaylist(playlistId);

        checkOwner(playlist);
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Target song with ID " + songId + " not found"));

        if (!playlist.getSongs().contains(song)) {
            throw new EntityNotFoundException(
                    "Target song with ID " + songId + " not in playlist with ID " + playlistId);
        }
        playlist.getSongs().remove(song);

        Playlist saved = playlistRepository.save(playlist);

        notificationService.notifyPlaylistChange(playlistId, "/deleteSong/" + songId,
                clusterService.getClustersByPlaylistId(playlistId));
        notificationService.sendNotification(
                "removed song \"" + song.getName() + "\" from playlist \"" + playlist.getName() + "\"",
                getUsersWithAccessToPlaylist(playlistId),
                RefetchEntityType.PLAYLIST,
                playlistId,
                RefetchActionType.UPDATE);
        return saved;
    }

    /**
     * Update the songs of a playlist
     *
     * @param playlistId the id of the playlist to update the songs from
     * @param songIds a list of the ids of songs to update
     * @return the updated playlist
     */
    public Playlist updatePlaylistSongs(Long playlistId, List<Long> songIds) {
        Playlist playlist = getPlaylist(playlistId);
        checkOwner(playlist);
        List<Song> songs = new ArrayList<>();
        for (Long songId : songIds) {
            Song song = songRepository.findById(songId)
                    .orElseThrow(() -> new EntityNotFoundException("Target song with ID " + songId + " not found"));
            songs.add(song);
        }
        playlist.setSongs(songs);
        Playlist saved = playlistRepository.save(playlist);
        notificationService.sendNotification(
                "updated songs of playlist \"" + saved.getName() + "\"",
                getUsersWithAccessToPlaylist(playlistId),
                RefetchEntityType.PLAYLIST,
                playlistId,
                RefetchActionType.UPDATE);
        notificationService.notifyCluster(clusterService.getClustersByPlaylistId(playlistId));
        return saved;
    }

    /**
     * Delete a playlist
     *
     * @param id the ID of the playlist to delete
     */
    @PreAuthorize("hasAnyAuthority('NET_USER', 'NET_ADMIN', 'SYSTEM_ADMIN')")
    public void deletePlaylist(Long id) {
        Playlist playlist = getPlaylistWithSongs(id);

        checkOwner(playlist);

        if (isReferencedByEntity(id)) {
            throw new EntityInUseException("Cannot delete Playlist while still in use.");
        }

        notificationService.notifyPlaylistChange(id, "/delete",
                clusterService.getClustersByPlaylistId(playlist.getId()));
        notificationService.sendNotification(
                "deleted playlist \"" + playlist.getName() + "\"",
                getUsersWithAccessToPlaylist(id),
                RefetchEntityType.PLAYLIST,
                id,
                RefetchActionType.DELETE);
        playlistRepository.delete(playlist);
    }

    /**
     * Check if the authenticated user is the owner of the given playlist.
     *
     * @param playlist the playlist to check
     */
    private void checkOwner(Playlist playlist) {
        if (playlist.getOwner() == null) {
            throw new InvalidEntityException("Encountered playlist without owner");
        }
        if (!playlist.getOwner().getId().equals(userxService.getAuthenticatedUser().getId())) {
            throw new AccessDeniedException("Access denied: not your playlist");
        }
    }

    /**
     * Check if the authenticated user has access to the given playlist.
     *
     * @param playlist the playlist to check. If the playlist is private or draft,
     *                 the authenticated user must be the owner.
     */
    private void checkAccess(Playlist playlist) {
        if (playlist.getState() == State.PRIVATE || playlist.getState() == State.DRAFT) {
            checkOwner(playlist);
        }
    }

    /**
     * Validate a playlist before saving
     *
     * @param playlist the playlist to validate
     */
    private void validatePlaylist(Playlist playlist) {
        if (playlist.getName() == null || playlist.getName().trim().isEmpty()) {
            throw new InvalidEntityException("Playlist name cannot be empty");
        }

        if (playlist.getState() == null) {
            throw new InvalidEntityException("Playlist must have a state");
        }

        if (playlist.getOwner() == null) {
            throw new InvalidEntityException("Playlist must have an owner");
        }
    }
}
