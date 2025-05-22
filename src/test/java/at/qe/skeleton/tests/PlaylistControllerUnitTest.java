package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.PlaylistCreateDTO;
import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.mappers.PlaylistCreateMapper;
import at.qe.skeleton.mappers.PlaylistMapper;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.State;
import at.qe.skeleton.services.PlaylistService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "user1", authorities = {"NET_USER"})
public class PlaylistControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PlaylistService playlistService;

    @MockBean
    private PlaylistMapper playlistMapper;

    @MockBean
    private PlaylistCreateMapper playlistCreateMapper;

    @Autowired
    private ObjectMapper objectMapper;

    private Playlist testPlaylist;
    private PlaylistDTO playlistDTO;
    private PlaylistCreateDTO playlistCreateDTO;

    @BeforeEach
    void setup() {
        testPlaylist = new Playlist();
        testPlaylist.setId(1L);
        testPlaylist.setName("Test Playlist");
        testPlaylist.setDescription("Test Description");
        testPlaylist.setState(State.PUBLIC);

        playlistDTO = new PlaylistDTO(1L, "Test Playlist", "Test Description", true, State.PUBLIC, new ArrayList<>());

        playlistCreateDTO = new PlaylistCreateDTO("Test Playlist", "Test Description", State.PUBLIC);
    }

    @Test
    void testGetAllPlaylists() throws Exception {
        Mockito.when(playlistService.getAllPlaylists()).thenReturn(List.of(testPlaylist));
        Mockito.when(playlistMapper.mapTo(testPlaylist)).thenReturn(playlistDTO);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/playlists"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Test Playlist"));
    }

    @Test
    void testGetPlaylistById() throws Exception {
        Mockito.when(playlistService.getPlaylist(1L)).thenReturn(testPlaylist);
        Mockito.when(playlistMapper.mapTo(testPlaylist)).thenReturn(playlistDTO);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/playlists/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Playlist"));
    }

    @Test
    void testGetPlaylistByIdNotFound() throws Exception {
        Mockito.when(playlistService.getPlaylist(999L)).thenThrow(new EntityNotFoundException("Playlist not found"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/playlists/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreatePlaylist() throws Exception {
        Mockito.when(playlistCreateMapper.mapFrom(playlistCreateDTO)).thenReturn(testPlaylist);
        Mockito.when(playlistService.savePlaylist(testPlaylist)).thenReturn(testPlaylist);
        Mockito.when(playlistMapper.mapTo(testPlaylist)).thenReturn(playlistDTO);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/playlists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(playlistCreateDTO))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Playlist"));
    }

    @Test
    void testUpdatePlaylist() throws Exception {
        Mockito.when(playlistMapper.mapFrom(playlistDTO)).thenReturn(testPlaylist);
        Mockito.when(playlistService.updatePlaylist(1L, testPlaylist)).thenReturn(testPlaylist);
        Mockito.when(playlistMapper.mapTo(testPlaylist)).thenReturn(playlistDTO);

        mockMvc.perform(MockMvcRequestBuilders.put("/api/playlists/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(playlistDTO))

                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void testAddExistingSongToPlaylist() throws Exception {
        Mockito.when(playlistService.addSongToPlaylist(1L, 100L)).thenReturn(testPlaylist);
        Mockito.when(playlistMapper.mapTo(testPlaylist)).thenReturn(playlistDTO);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/playlists/1/songs/100")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Playlist"));
    }

    @Test
    void testAddExistingSongToPlaylistNotFound() throws Exception {
        Mockito.when(playlistService.addSongToPlaylist(1L, 100L))
                .thenThrow(new EntityNotFoundException("Song or playlist not found"));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/playlists/1/songs/100")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isNotFound());
    }


    @Test
    void testRemoveSongFromPlaylist() throws Exception {
        Mockito.when(playlistService.removeSongFromPlaylist(1L, 100L)).thenReturn(testPlaylist);
        Mockito.when(playlistMapper.mapTo(testPlaylist)).thenReturn(playlistDTO);

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/playlists/1/songs/100")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void testRemoveSongFromPlaylistNotFound() throws Exception {
        Mockito.when(playlistService.removeSongFromPlaylist(1L, 100L))
                .thenThrow(new EntityNotFoundException("Song or playlist not found"));

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/playlists/1/songs/100")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeletePlaylist() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/playlists/1")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isNoContent());

        Mockito.verify(playlistService).deletePlaylist(1L);
    }
}
