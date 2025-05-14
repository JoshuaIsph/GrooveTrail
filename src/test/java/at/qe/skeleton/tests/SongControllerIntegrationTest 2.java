package at.qe.skeleton.tests;

import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.SongRepository;
import at.qe.skeleton.services.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class SongControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserxService userService;

    @Autowired
    private SongRepository songRepository;
    @Autowired
    private SongService songService;

    @BeforeEach
    public void setUp() {
        songRepository.findAll().forEach(song -> {
            songRepository.delete(song);
        });
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetSongFile() throws Exception {
        Userx admin = userService.getUserByUsername("admin");
        assertNotNull(admin, "Admin user should not be null");

        Song testSong = new Song();
        testSong.setName("Erik Satie - Gymnopedie No. 1");
        testSong.setArtist("Kevin MacLeod");
        testSong.setDuration(187);
        testSong.setPath("/audio/kevin-macleod-erik-satie-gymnopedie-no1.mp3");
        testSong = songRepository.save(testSong);
        assertNotNull(testSong, "Test song should not be null");

        mockMvc.perform(MockMvcRequestBuilders.get("/api/songs/{songId}/file", testSong.getId())
                        .contentType("audio/mpeg"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Content-Length"))
                .andExpect(header().string("Content-Length", org.hamcrest.Matchers.not("0")));
    }
}