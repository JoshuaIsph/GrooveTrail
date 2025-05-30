package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.TimedPlaybackRepository;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.UserxService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@WithMockUser(username = "user1", authorities = { "NET_ADMIN" })
public class TimedPlaybackControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TimedPlaybackRepository timeframeRepository;

    private static final String BASE_URL = "/api/timedPlaybacks";
    private static final String NAME = "Test Playlist";
    private static final String START_TIME = "10:00:00";
    private static final String END_TIME = "11:00:00";
    private static final String MODE = "TIMED";

    private Long testTimedPlaybackId;
    @Autowired
    private PlaylistRepository playlistRepository;
    @Autowired
    private PlaylistService playlistService;
    @Autowired
    private NetService netService;
    @Autowired
    private UserxService userxService;

    private void authenticateAs(String username, String... authorities) {
        List<GrantedAuthority> auths = Arrays.stream(authorities)
                .map(role -> (org.springframework.security.core.GrantedAuthority) () -> role)
                .toList();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, "password", auths));
    }

    Playlist createPlaylist(String name, String description, State state) {
        Playlist playlist = new Playlist();
        playlist.setName(name);
        playlist.setDescription(description);
        playlist.setState(state);
        return playlistService.savePlaylist(playlist);
    }

    Net createNet(String name, ModeConfig modeConfig) {
        authenticateAs("admin", "SYSTEM_ADMIN");
        Userx user1 = userxService.getUserByUsername("user1"); // roles NET_ADMIN, NET_USER
        Userx user2 = userxService.getUserByUsername("user2"); // roles NET_USER
        Net net = new Net();
        net.setName(name);
        net.setModeConfig(modeConfig);
        net.setIsPlaying(true);
        net.setMembers(new HashSet<>(Set.of(user1, user2)));
        net.setDefaultPlaylist(createPlaylist("Default Playlist", "Default Playlist Description", State.PUBLIC));
        Net saved = netService.saveNet(net);
        authenticateAs("user1", "NET_USER");
        return saved;
    }

    @BeforeEach
    @WithMockUser(username = "user1", authorities = { "NET_USER" })
    void setup() {
        timeframeRepository.findAll().forEach(timedPlayback -> timeframeRepository.delete(timedPlayback));

        TimedPlayback timedPlayback = new TimedPlayback();
        timedPlayback.setNet(createNet("Test Net", new ModeConfig()));
        timedPlayback.setName(NAME);
        timedPlayback.setStartTime(LocalTime.parse(START_TIME));
        timedPlayback.setEndTime(LocalTime.parse(END_TIME));
        timedPlayback.setPlaylist(createPlaylist(NAME, "Test Playlist Desc", State.PUBLIC));
        TimedPlayback saved = timeframeRepository.save(timedPlayback);
        testTimedPlaybackId = saved.getId();
    }

    @Test
    void testGetAllTimeframes() throws Exception {
        authenticateAs("admin", "SYSTEM_ADMIN");
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testTimedPlaybackId))
                .andExpect(jsonPath("$[0].name").value(NAME))
                .andExpect(jsonPath("$[0].startTime").value(START_TIME))
                .andExpect(jsonPath("$[0].endTime").value(END_TIME));
    }

    @Test
    void testGetTimeframeById() throws Exception {
        mockMvc.perform(get(BASE_URL + "/" + testTimedPlaybackId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testTimedPlaybackId))
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.startTime").value(START_TIME))
                .andExpect(jsonPath("$.endTime").value(END_TIME));
    }

    @Test
    void testGetTimeframeByIdNotFound() throws Exception {
        mockMvc.perform(get(BASE_URL + "/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateTimeframe() throws Exception {
        final String NAME_NEW = "New Name";
        TimedPlaybackCreateDTO dto = new TimedPlaybackCreateDTO(NAME_NEW, 1L, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME), 1L);
        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value(NAME_NEW))
                .andExpect(jsonPath("$.startTime").value(START_TIME))
                .andExpect(jsonPath("$.endTime").value(END_TIME));
    }

    @Test
    void testUpdateTimeframe() throws Exception {
        final String UPDATED_NAME = "Updated Playlist Name";

        TimedPlaybackDTO updateDto = new TimedPlaybackDTO(testTimedPlaybackId, 1L, UPDATED_NAME, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME), 1L);

        mockMvc.perform(put(BASE_URL + "/" + testTimedPlaybackId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testTimedPlaybackId))
                .andExpect(jsonPath("$.name").value(UPDATED_NAME))
                .andExpect(jsonPath("$.startTime").value(START_TIME))
                .andExpect(jsonPath("$.endTime").value(END_TIME));
    }

    @Test
    void testDeleteTimeframe() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/" + testTimedPlaybackId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE_URL + "/" + testTimedPlaybackId))
                .andExpect(status().isNotFound());
    }
}