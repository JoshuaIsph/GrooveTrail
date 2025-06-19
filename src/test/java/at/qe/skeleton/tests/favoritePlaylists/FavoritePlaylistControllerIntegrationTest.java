package at.qe.skeleton.tests.favoritePlaylists;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "admin", authorities = {"NET_USER", "NET_ADMIN"})
class FavoritePlaylistControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final Long PLAYLIST_ID_1 = 1L;
    private final Long PLAYLIST_ID_2 = 2L;
    private final String BASE_URL = "/api/favorites";

    @Test
    void testGetFavoritesInitiallyEmpty() throws Exception {
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void testAddFavoritePlaylist() throws Exception {
        mockMvc.perform(post(BASE_URL + "/" + PLAYLIST_ID_1))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(PLAYLIST_ID_1));
    }

    @Test
    void testAddFavoritePlaylistAlreadyExists() throws Exception {
        mockMvc.perform(post("/api/favorites/" + PLAYLIST_ID_1))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        mockMvc.perform(post("/api/favorites/" + PLAYLIST_ID_1))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    void testRemoveFavoritePlaylist() throws Exception {
        mockMvc.perform(post("/api/favorites/" + PLAYLIST_ID_2))
                .andExpect(status().isOk());

        mockMvc.perform(delete(BASE_URL + "/" + PLAYLIST_ID_2))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void testRemoveFavoriteNotPresent() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/" + PLAYLIST_ID_2))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    void testAddFavoriteInvalidPlaylistId() throws Exception {
        mockMvc.perform(post(BASE_URL + "/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testRemoveFavoriteInvalidPlaylistId() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/99999"))
                .andExpect(status().isNotFound());
    }
}
