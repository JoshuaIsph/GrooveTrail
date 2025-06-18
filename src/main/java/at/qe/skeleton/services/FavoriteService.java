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
public class FavoriteService {

    private static final Logger log = LoggerFactory.getLogger(FavoriteService.class);
    private final PlaylistService playlistService;
    private final UserxService userxService;

    public FavoriteService(PlaylistService playlistService, UserxService userxService) {
        this.playlistService = playlistService;
        this.userxService = userxService;
    }

    public Set<Playlist> getFavorites() {
        Userx user = userxService.getAuthenticatedUser();
        return user.getFavoritePlaylists();
    }

    public Boolean addFavorite(Long playlistId) {
        Userx user = userxService.getAuthenticatedUser();
        Playlist playlist = playlistService.getPlaylist(playlistId);
        log.debug("Adding playlist {} to favorites of user {}", playlist, user);
        boolean isNew = user.getFavoritePlaylists().add(playlist);
        userxService.updateFavoritePlaylists(user, user.getFavoritePlaylists());
        return isNew;
    }

    public Boolean removeFavorite(Long playlistId) {
        Userx user = userxService.getAuthenticatedUser();
        Playlist playlist = playlistService.getPlaylist(playlistId);
        boolean wasFavorite = user.getFavoritePlaylists().remove(playlist);
        userxService.updateFavoritePlaylists(user, user.getFavoritePlaylists());
        return wasFavorite;
    }
}
