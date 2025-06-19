package at.qe.skeleton.tests;

import at.qe.skeleton.model.Playback;
import at.qe.skeleton.repositories.PlaybackRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "user1", authorities = { "NET_USER" })
public class PlaybackControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PlaybackRepository playbackRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Long testPlaybackId;

    @BeforeEach
    void setup() {
        Playback playback = new Playback();
        playback.setName("Test Playback");
        playback.setStartTime(LocalDateTime.now());
        playback.setEndTime(LocalDateTime.now().plusHours(1));
        Playback saved = playbackRepository.save(playback);
        testPlaybackId = saved.getId();
    }

    @Test
    void testGetAllPlaybacks() throws Exception {
        mockMvc.perform(get("/api/playbacks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testPlaybackId))
                .andExpect(jsonPath("$[0].name").value("Test Playback"));
    }

    @Test
    void testGetPlaybackById() throws Exception {
        mockMvc.perform(get("/api/playbacks/" + testPlaybackId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testPlaybackId))
                .andExpect(jsonPath("$.name").value("Test Playback"));
    }
}