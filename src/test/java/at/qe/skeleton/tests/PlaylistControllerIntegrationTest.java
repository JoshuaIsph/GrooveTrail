package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.PlaylistCreateDTO;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.model.State;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.SongRepository;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.RaspberryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;


import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@WithMockUser(username = "user1", authorities = {"NET_USER", "SYSTEM_ADMIN"})
public class PlaylistControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SongRepository songRepository;

    @Autowired
    private PlaylistRepository playlistRepository;

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RaspberryService raspberryService;

    private static final String BASE_URL = "/api/playlists";
    private static final String NAME = "Test Playlist";
    private static final String DESCRIPTION = "Test Playlist Description";
    private static final State STATE = State.PRIVATE;
    private Long testPlaylistId;
    private Long testPublicPlaylistId;
    private Song song;
    private static final String NAME_SONG = "Test Song";

    private Playlist createPlaylist(String name, String description, State state) {
        Playlist playlist = new Playlist();
        playlist.setName(name);
        playlist.setDescription(description);
        playlist.setState(state);
        return playlistService.savePlaylist(playlist);
    }

    private void authenticateAs(String username, String... authorities) {
        List<GrantedAuthority> auths =
                Arrays.stream(authorities)
                        .map(role -> (org.springframework.security.core.GrantedAuthority) () -> role)
                        .toList();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, "password", auths)
        );
    }

    @BeforeEach
    @WithMockUser(username = "user1", authorities = {"NET_USER"})
    void setup() {
        playlistRepository.findAll().forEach(playlist -> playlistRepository.delete(playlist));
        songRepository.findAll().forEach(song -> songRepository.delete(song));

        Playlist privatePlaylist = createPlaylist(NAME, DESCRIPTION, STATE);
        testPlaylistId = privatePlaylist.getId();
        Playlist publicPlaylist = createPlaylist(NAME, DESCRIPTION, State.PUBLIC);
        testPublicPlaylistId = publicPlaylist.getId();

        song = new Song();
        song.setName(NAME_SONG);
        song.setArtist("Test Artist");
        song.setPath("/test/path");
        song.setDuration(100);
        song = songRepository.save(song);
    }

    @Test
    void testGetAllPlaylists() throws Exception {
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testPlaylistId))
                .andExpect(jsonPath("$[0].name").value(NAME));
    }

    @Test
    void testGetPlaylistById() throws Exception {
        mockMvc.perform(get(BASE_URL + "/" + testPlaylistId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testPlaylistId))
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.state").value(STATE.toString()));
    }

    @Test
    void testGetPublicPlaylistById() throws Exception {
        authenticateAs("user2", "NET_USER");
        mockMvc.perform(get(BASE_URL + "/" + testPublicPlaylistId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testPublicPlaylistId))
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.state").value(State.PUBLIC.toString()))
                .andExpect(jsonPath("$.isOwnedByUser").value(false));
    }

    @Test
    void testGetPlaylistByIdUnauthorized() throws Exception {
        authenticateAs("user2", "NET_USER");
        mockMvc.perform(get(BASE_URL + "/" + testPlaylistId))
                .andExpect(status().isForbidden());
    }

    @Test
    void testGetPlaylistByIdNotFound() throws Exception {
        mockMvc.perform(get(BASE_URL + "/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreatePlaylist() throws Exception {
        final String NAME_NEW = "New Name";
        final String DESCRIPTION_NEW = "New Description";
        final State STATE_PRIVATE = State.PRIVATE;
        PlaylistCreateDTO dto = new PlaylistCreateDTO(NAME_NEW, DESCRIPTION_NEW, STATE_PRIVATE);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value(NAME_NEW))
                .andExpect(jsonPath("$.isOwnedByUser").value(true));
    }

    @Test
    void testUpdatePlaylist() throws Exception {
        final String UPDATED_NAME = "Updated Playlist Name";
        final String UPDATED_DESCRIPTION = "Updated Description";
        final State UPDATED_STATE = State.PRIVATE;

        PlaylistCreateDTO updateDto = new PlaylistCreateDTO(UPDATED_NAME, UPDATED_DESCRIPTION, UPDATED_STATE);

        mockMvc.perform(put(BASE_URL + "/" + testPlaylistId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testPlaylistId))
                .andExpect(jsonPath("$.name").value(UPDATED_NAME))
                .andExpect(jsonPath("$.description").value(UPDATED_DESCRIPTION))
                .andExpect(jsonPath("$.isOwnedByUser").value(true));
    }

    @Test
    @Transactional
    void testAddExistingSongToPlaylist() throws Exception {
        mockMvc.perform(post(BASE_URL + "/" + testPlaylistId + "/songs/" + song.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testPlaylistId))
                .andExpect(jsonPath("$.songs[0].id").value(song.getId()))
                .andExpect(jsonPath("$.songs[0].title").value(NAME_SONG));
    }

    @Test
    void testRemoveSongFromPlaylist() throws Exception {
        mockMvc.perform(post(BASE_URL + "/" + testPlaylistId + "/songs/" + song.getId()));

        mockMvc.perform(delete(BASE_URL + "/" + testPlaylistId + "/songs/" + song.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.songs").isArray())
                .andExpect(jsonPath("$.songs.length()").value(0));
    }


    @Test
    void testDeletePlaylist() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/" + testPlaylistId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE_URL + "/" + testPlaylistId))
                .andExpect(status().isNotFound());
    }
}
