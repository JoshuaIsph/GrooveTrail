package at.qe.skeleton.tests;

import at.qe.skeleton.repositories.SongRepository;
import at.qe.skeleton.services.*;
import at.qe.skeleton.model.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

@SpringBootTest
@AutoConfigureMockMvc
public class SongControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SongService songService;

    @MockBean
    private SongRepository songRepository;

    private Song song;

    @BeforeEach
    public void setUp() {
        song = new Song();
        song.setId(1L);
        song.setName("Erik Satie - Gymnopedie No. 1");
        song.setArtist("Kevin MacLeod");
        song.setPath("audio/kevin-macleod-erik-satie-gymnopedie-no1.mp3");
        song.setDuration(187);
    }

    @Test
    @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
    void testGetSongFile() throws Exception {
        Long songId = 1L;
        Mockito.when(songRepository.findById(1L)).thenReturn(Optional.of(song));
        Mockito.when(songService.getSongFile(1L))
                .thenReturn(Optional.of(new ClassPathResource("audio/kevin-macleod-erik-satie-gymnopedie-no1.mp3")));


        mockMvc.perform(MockMvcRequestBuilders.get("/api/songs/{id}/file", songId)
                        .contentType("audio/mpeg"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Content-Length"))
                .andExpect(header().string("Content-Length", org.hamcrest.Matchers.not("0")));
    }

    @Test
    @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
    void testGetSongFileNotFound() throws Exception {
        Long songId = 999L;
        Mockito.when(songService.loadSong(songId)).thenReturn(Optional.empty());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/songs/{id}/file", songId)
                        .contentType("audio/mpeg"))
                .andExpect(status().isNotFound());
    }
}