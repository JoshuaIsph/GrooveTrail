package at.qe.skeleton.tests.favoritePlaylists;

import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.mappers.PlaylistMapper;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.State;
import at.qe.skeleton.services.FavoritePlaylistService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", authorities = {"NET_USER"})
class FavoritePlaylistControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FavoritePlaylistService favoritePlaylistService;

    @MockBean
    private PlaylistMapper playlistMapper;

    @Autowired
    private ObjectMapper objectMapper;

    private Playlist playlist1;
    private Playlist playlist2;

    private PlaylistDTO dto1;
    private PlaylistDTO dto2;

    @BeforeEach
    void setUp() {
        playlist1 = new Playlist();
        playlist1.setId(1L);
        playlist1.setName("Chill");
        playlist1.setDescription("Relaxing vibes");
        playlist1.setState(State.PUBLIC);

        playlist2 = new Playlist();
        playlist2.setId(2L);
        playlist2.setName("Workout");
        playlist2.setDescription("Energetic songs");
        playlist2.setState(State.PUBLIC);

        dto1 = new PlaylistDTO(1L, "Chill", "Relaxing vibes", true, State.PUBLIC, Collections.emptyList());
        dto2 = new PlaylistDTO(2L, "Workout", "Energetic songs", true, State.PUBLIC, Collections.emptyList());
    }

    @Test
    void testGetFavoritesReturnsEmptyList() throws Exception {
        when(favoritePlaylistService.getFavorites()).thenReturn(Collections.emptySet());

        mockMvc.perform(get("/api/favorites"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(favoritePlaylistService).getFavorites();
    }

    @Test
    void testGetFavoritesReturnsList() throws Exception {
        when(favoritePlaylistService.getFavorites()).thenReturn(Set.of(playlist1, playlist2));
        when(playlistMapper.mapTo(playlist1)).thenReturn(dto1);
        when(playlistMapper.mapTo(playlist2)).thenReturn(dto2);

        mockMvc.perform(get("/api/favorites"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].id", containsInAnyOrder(1, 2)))
                .andExpect(jsonPath("$[?(@.id == 1)].name", hasItem("Chill")))
                .andExpect(jsonPath("$[?(@.id == 2)].name", hasItem("Workout")));

        verify(favoritePlaylistService).getFavorites();
        verify(playlistMapper).mapTo(playlist1);
        verify(playlistMapper).mapTo(playlist2);
    }

    @Test
    void testAddFavoriteReturnsTrue() throws Exception {
        when(favoritePlaylistService.addFavorite(1L)).thenReturn(true);

        mockMvc.perform(post("/api/favorites/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(favoritePlaylistService).addFavorite(1L);
    }

    @Test
    void testAddFavoriteReturnsFalseIfAlreadyFavorited() throws Exception {
        when(favoritePlaylistService.addFavorite(1L)).thenReturn(false);

        mockMvc.perform(post("/api/favorites/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));

        verify(favoritePlaylistService).addFavorite(1L);
    }

    @Test
    void testRemoveFavoriteReturnsTrue() throws Exception {
        when(favoritePlaylistService.removeFavorite(2L)).thenReturn(true);

        mockMvc.perform(delete("/api/favorites/2"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(favoritePlaylistService).removeFavorite(2L);
    }

    @Test
    void testRemoveFavoriteReturnsFalseIfNotInFavorites() throws Exception {
        when(favoritePlaylistService.removeFavorite(2L)).thenReturn(false);

        mockMvc.perform(delete("/api/favorites/2"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));

        verify(favoritePlaylistService).removeFavorite(2L);
    }
}
