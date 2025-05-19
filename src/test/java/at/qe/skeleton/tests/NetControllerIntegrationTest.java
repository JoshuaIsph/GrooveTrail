package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.NetRepository;
import at.qe.skeleton.repositories.UserxRepository;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.TimedPlaybackService;
import at.qe.skeleton.services.UserxService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
public class NetControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private NetRepository netRepository;

    @Autowired
    private NetService netService;

    @Autowired
    private TimedPlaybackService timedPlaybackService;

    @Autowired
    private UserxRepository userxRepository;

    @Autowired
    private PlaylistService playlistService;

    private static final String BASE_URL = "/api/nets";
    private static final String NAME = "Test Net";
    private static final String START_TIME = "10:00:00";
    private static final String END_TIME = "11:00:00";
    private static final String TIMED_NAME = "Timed Timeframe";
    private static final String NIGHT_NAME = "Night Timeframe";

    private Long testNetId;
    private Long timedId;
    private Long nightId;
    private PlaylistDTO playlistDTO;
    @Autowired
    private UserxService userxService;

    Userx createUser(String username) {
        Userx user = new Userx();
        user.setUsername(username);
        user.setEnabled(true);
        user.setEmail(username + "@example.com");
        user.setPassword("<PASSWORD>");
        user.setRoles(Set.of(UserxRole.NET_USER));
        return userxService.saveUser(user);
    }

    Playlist createPlaylist(String name, String description, State state) {
        Playlist playlist = new Playlist();
        playlist.setName(name);
        playlist.setDescription(description);
        playlist.setState(state);
        return playlistService.savePlaylist(playlist);
    }

    ModeConfig createModeConfig(ModeType mode, int timeout, TimedPlayback timed, TimedPlayback night) {
        ModeConfig config = new ModeConfig();
        config.setEcoTimeout(timeout);
        return config;
    }

    TimedPlayback createTimeframe(String name, LocalTime startTime, LocalTime endTime) {
        TimedPlayback timeframe = new TimedPlayback();
        timeframe.setName(name);
        timeframe.setStartTime(startTime);
        timeframe.setEndTime(endTime);
        timeframe.setPlaylist(createPlaylist("Test Playlist", "Test Playlist Desc", State.PUBLIC));
        return timedPlaybackService.saveTimedPlayback(timeframe);
    }

    Net createNet(String name) {
        TimedPlayback timedTimeframe = createTimeframe(TIMED_NAME, LocalTime.parse(START_TIME),
                LocalTime.parse(END_TIME));
        timedId = timedTimeframe.getId();
        TimedPlayback nightTimeframe = createTimeframe(NIGHT_NAME, LocalTime.parse(START_TIME),
                LocalTime.parse(END_TIME));
        nightId = nightTimeframe.getId();
        ModeConfig modeConfig = createModeConfig(ModeType.TIMED, 100, timedTimeframe, nightTimeframe);
        Net net = new Net();
        net.setName(name);
        net.setModeConfig(modeConfig);
        net.setDefaultPlaylist(createPlaylist("Default Playlist", "Default Playlist Desc", State.PUBLIC));
        return netService.saveNet(net);
    }

    @BeforeEach
    @WithMockUser(username = "user1", authorities = { "NET_USER" })
    void setup() {
        netRepository.findAll().forEach(net -> netRepository.delete(net));

        Net testNet = createNet(NAME);
        testNetId = testNet.getId();
        playlistDTO = new PlaylistDTO(1L, NAME, NAME, true, State.PUBLIC, null);
    }

    @Test
    void testGetAllNets() throws Exception {
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testNetId))
                .andExpect(jsonPath("$[0].name").value(NAME));
    }

    @Test
    void testGetNetById() throws Exception {
        mockMvc.perform(get(BASE_URL + "/" + testNetId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testNetId))
                .andExpect(jsonPath("$.name").value(NAME));
    }

    @Test
    void testGetNetByIdNotFound() throws Exception {
        mockMvc.perform(get(BASE_URL + "99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetMembersOfNetById() throws Exception {
        Userx member = createUser("memberx");
        netService.addMemberToNet(testNetId, member.getId());

        mockMvc.perform(get(BASE_URL + "/" + testNetId + "/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members[0].username").value("memberx"))
                .andExpect(jsonPath("$.members[0].id").value(member.getId()));
    }

    @Test
    void testCreateNet() throws Exception {
        final String NAME_NEW = "New Net";
        NetCreateDTO dto = new NetCreateDTO(NAME_NEW, 1L);

        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value(NAME_NEW));
    }

    /*
    @Test
    void testUpdateNet() throws Exception {
        final String UPDATED_NAME = "Updated Net Name";

        ModeConfigDTO configDto = new ModeConfigDTO(0, true, true, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME), List.of());
        NetDTO updateDto = new NetDTO(testNetId, UPDATED_NAME, configDto, playlistDTO, playlistDTO);

        mockMvc.perform(put(BASE_URL + "/" + testNetId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testNetId))
                .andExpect(jsonPath("$.name").value(UPDATED_NAME));
    }
    
     */

    @Test
    void testAddMemberToNet() throws Exception {
        String USERNAME = "newuser";
        Userx newUser = createUser(USERNAME);

        mockMvc.perform(post(BASE_URL + "/" + testNetId + "/members/" + newUser.getId())
                .with(csrf()))
                .andExpect(status().isOk());

        mockMvc.perform(get(BASE_URL + "/" + testNetId + "/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members[0].username").value(USERNAME));
    }

    @Test
    void testRemoveMemberFromNet() throws Exception {
        Userx existing = createUser("removable");
        netService.addMemberToNet(testNetId, existing.getId());

        mockMvc.perform(delete(BASE_URL + "/" + testNetId + "/members/" + existing.getId())
                .with(csrf()))
                .andExpect(status().isOk());

        mockMvc.perform(get(BASE_URL + "/" + testNetId + "/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members").isArray())
                .andExpect(jsonPath("$.members").isEmpty());
    }

    @Test
    void testDeleteNet() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/" + testNetId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE_URL + testNetId))
                .andExpect(status().isNotFound());
    }
}
