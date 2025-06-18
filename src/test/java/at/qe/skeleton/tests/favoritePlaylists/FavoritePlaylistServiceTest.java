package at.qe.skeleton.tests.favoritePlaylists;

import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.FavoritePlaylistService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.UserxService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@WithMockUser(username = "admin", authorities = {"NET_USER", "NET_ADMIN"})
class FavoritePlaylistServiceTest {

    @Autowired
    private FavoritePlaylistService favoritePlaylistService;

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private UserxService userxService;

    private Playlist playlist1;
    private Playlist playlist2;
    private Userx user;

    @BeforeEach
    void setUp() {
        playlist1 = playlistService.getPlaylist(1L);
        playlist2 = playlistService.getPlaylist(2L);

        user = userxService.getAuthenticatedUser();
        user.setFavoritePlaylists(new HashSet<>());
        userxService.updateFavoritePlaylists(user, user.getFavoritePlaylists());
    }

    @Test
    void testAddFavorite() {
        assertTrue(favoritePlaylistService.addFavorite(playlist1.getId()));
        assertTrue(userxService.getAuthenticatedUser().getFavoritePlaylists().contains(playlist1));
    }

    @Test
    void testAddFavoriteTwiceReturnsFalse() {
        assertTrue(favoritePlaylistService.addFavorite(playlist1.getId()));
        assertFalse(favoritePlaylistService.addFavorite(playlist1.getId()));
    }

    @Test
    void testRemoveFavorite() {
        favoritePlaylistService.addFavorite(playlist1.getId());
        assertTrue(favoritePlaylistService.removeFavorite(playlist1.getId()));
        assertFalse(userxService.getAuthenticatedUser().getFavoritePlaylists().contains(playlist1));
    }

    @Test
    void testRemoveNotExistingFavoriteReturnsFalse() {
        assertFalse(favoritePlaylistService.removeFavorite(playlist2.getId()));
    }

    @Test
    void testGetFavorites() {
        favoritePlaylistService.addFavorite(playlist1.getId());
        Set<Playlist> favorites = favoritePlaylistService.getFavorites();
        assertNotNull(favorites);
        assertTrue(favorites.contains(playlist1));
        assertFalse(favorites.contains(playlist2));
    }

    @Test
    void testAddFavoriteInvalidIdThrows() {
        assertThrows(EntityNotFoundException.class, () -> favoritePlaylistService.addFavorite(99999L));
    }

    @Test
    void testRemoveFavoriteInvalidIdThrows() {
        assertThrows(EntityNotFoundException.class, () -> favoritePlaylistService.removeFavorite(99999L));
    }
}
