package at.qe.skeleton.services;

import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Userx;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class FavoriteService {

    private final PlaylistService playlistService;
    private final UserxService userxService;

    public FavoriteService(PlaylistService playlistService, UserxService userxService) {
        this.playlistService = playlistService;
        this.userxService = userxService;
    }

    public Set<Playlist> getFavorites(Long userId) {
        Userx user = userxService.getUser(userId);
        return user.getFavoritePlaylists();
    }

    public Boolean addFavorite(Long userId, Long playlistId) {
        Userx user = userxService.getUser(userId);
        Playlist playlist = playlistService.getPlaylist(playlistId);
        boolean isNew = user.getFavoritePlaylists().add(playlist);
        userxService.saveUser(user);
        return isNew;
    }

    public Boolean removeFavorite(Long userId, Long playlistId) {
        Userx user = userxService.getUser(userId);
        Playlist playlist = playlistService.getPlaylist(playlistId);
        boolean wasFavorite = user.getFavoritePlaylists().remove(playlist);
        userxService.saveUser(user);
        return wasFavorite;
    }
}
