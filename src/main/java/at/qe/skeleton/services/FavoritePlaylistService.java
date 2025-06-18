package at.qe.skeleton.services;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Userx;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@PreAuthorize("isAuthenticated()")
public class FavoritePlaylistService {

    private static final Logger log = LoggerFactory.getLogger(FavoritePlaylistService.class);
    private final PlaylistService playlistService;
    private final UserxService userxService;

    public FavoritePlaylistService(PlaylistService playlistService, UserxService userxService) {
        this.playlistService = playlistService;
        this.userxService = userxService;
    }

    /**
     * Get favorite playlists of the authenticated user
     * @return a set of favorite playlists
     */
    public Set<Playlist> getFavorites() {
        Userx user = userxService.getAuthenticatedUser();
        return user.getFavoritePlaylists();
    }

    /**
     * Add a playlist to the set of favorite playlists of the authenticated user
     * @param playlistId the id of the playlist to add
     * @return true if the playlist is added and false if it was already in the set
     */
    public Boolean addFavorite(Long playlistId) {
        Userx user = userxService.getAuthenticatedUser();
        Playlist playlist = playlistService.getPlaylist(playlistId);
        log.debug("Adding playlist {} to favorites of user {}", playlist, user);
        boolean isNew = user.getFavoritePlaylists().add(playlist);
        userxService.updateFavoritePlaylists(user, user.getFavoritePlaylists());
        return isNew;
    }

    /**
     * Remove a playlist from the set of favorite playlists of the authenticated user
     * @param playlistId the id of the playlist to remove
     * @return true if the playlist was in the set and otherwise false
     */
    public Boolean removeFavorite(Long playlistId) {
        Userx user = userxService.getAuthenticatedUser();
        Playlist playlist = playlistService.getPlaylist(playlistId);
        boolean wasFavorite = user.getFavoritePlaylists().remove(playlist);
        userxService.updateFavoritePlaylists(user, user.getFavoritePlaylists());
        return wasFavorite;
    }
}
