package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.PlaylistCreateDTO;
import at.qe.skeleton.dtos.SongReferenceDTO;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.model.State;
import at.qe.skeleton.repositories.AbstractRepository;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.SongRepository;
import at.qe.skeleton.services.PlaylistService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
public class PlaylistControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PlaylistRepository playlistRepository;

    @Autowired
    private SongRepository songRepository;

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String BASE_URL = "/api/playlists";
    private static final String NAME = "Test Playlist";
    private static final String DESCRIPTION = "Test Playlist Description";
    private static final State STATE = State.PUBLIC;
    private Long testPlaylistId;
    private Song song;
    private static final String NAME_SONG = "Test Song";

    @BeforeEach
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void setup() {
        playlistRepository.findAll().forEach(playlist -> playlistRepository.delete(playlist));
        songRepository.findAll().forEach(song -> songRepository.delete(song));

        Playlist playlist = new Playlist();
        playlist.setName(NAME);
        playlist.setDescription(DESCRIPTION);
        Playlist saved = playlistRepository.save(playlist);
        testPlaylistId = saved.getId();

        song = new Song();
        song.setName(NAME_SONG);
        song.setArtist("Test Artist");
        song.setPath("/test/path");
        song.setDuration(100);
        song = songRepository.save(song);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetAllPlaylists() throws Exception {
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testPlaylistId))
                .andExpect(jsonPath("$[0].name").value(NAME));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetPlaylistById() throws Exception {
        mockMvc.perform(get(BASE_URL + "/" + testPlaylistId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testPlaylistId))
                .andExpect(jsonPath("$.name").value(NAME));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetPlaylistByIdNotFound() throws Exception {
        mockMvc.perform(get(BASE_URL + "99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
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
                .andExpect(jsonPath("$.name").value(NAME_NEW));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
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
                .andExpect(jsonPath("$.description").value(UPDATED_DESCRIPTION));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testAddExistingSongToPlaylist() throws Exception {
        SongReferenceDTO songReferenceDTO = new SongReferenceDTO(song.getId());

        mockMvc.perform(post(BASE_URL + "/" + testPlaylistId + "/songs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(songReferenceDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testPlaylistId))
                .andExpect(jsonPath("$.songs[0].id").value(song.getId()))
                .andExpect(jsonPath("$.songs[0].name").value(NAME_SONG));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testRemoveSongFromPlaylist() throws Exception {
        SongReferenceDTO songReferenceDTO = new SongReferenceDTO(song.getId());
        mockMvc.perform(post(BASE_URL + "/" + testPlaylistId + "/songs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(songReferenceDTO)));

        mockMvc.perform(delete(BASE_URL + "/" + testPlaylistId + "/songs/" + song.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.songs").isArray())
                .andExpect(jsonPath("$.songs.length()").value(0));
    }



    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testDeletePlaylist() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/" + testPlaylistId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE_URL + testPlaylistId))
                .andExpect(status().isNotFound());
    }
}
