package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.mappers.TimedPlaybackCreateMapper;
import at.qe.skeleton.mappers.TimedPlaybackMapper;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.TimedPlaybackService;
import at.qe.skeleton.services.UserxService;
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

import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
public class TimedPlaybackControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TimedPlaybackService timeframeService;
    @MockBean
    private TimedPlaybackMapper timeframeMapper;
    @MockBean
    private TimedPlaybackCreateMapper timeframeCreateMapper;
    @Autowired
    private PlaylistService playlistService;
    @Autowired
    private NetService netService;
    @Autowired
    private UserxService userxService;

    private final String BASE_URL = "/api/timedPlaybacks";
    private final Long ID = 1L;
    private final String NAME = "Test Timeframe";
    private final String MODE = "TIMED";
    private final String START_TIME = "10:00:00";
    private final String END_TIME = "12:00:00";
    private TimedPlayback testTimedPlayback;
    private TimedPlaybackDTO testTimedPlaybackDTO;
    private TimedPlaybackCreateDTO testTimedPlaybackCreateDTO;
    private Playlist playlist;

    Playlist createPlaylist(String name, String description, State state) {
        Playlist playlist = new Playlist();
        playlist.setName(name);
        playlist.setDescription(description);
        playlist.setState(state);
        return playlistService.savePlaylist(playlist);
    }

    Net createNet(String name, ModeConfig modeConfig) {
        Userx user1 = userxService.getUserByUsername("user1"); // roles NET_ADMIN, NET_USER
        Userx user2 = userxService.getUserByUsername("user2"); // roles NET_USER
        Net net = new Net();
        net.setName(name);
        net.setModeConfig(modeConfig);
        net.setIsPlaying(false);
        net.setMembers(new HashSet<>(Set.of(user1, user2)));
        net.setDefaultPlaylist(createPlaylist("Default Playlist", "Default Playlist Description", State.PUBLIC));
        return netService.saveNet(net);
    }

    TimedPlayback createTimeframe(String name, LocalTime startTime, LocalTime endTime) {
        TimedPlayback timedPlayback = new TimedPlayback();
        timedPlayback.setNet(createNet("Test Net", new ModeConfig()));
        timedPlayback.setName(name);
        timedPlayback.setStartTime(startTime);
        timedPlayback.setEndTime(endTime);
        timedPlayback.setPlaylist(playlist);
        return timedPlayback;
    }

    @BeforeEach
    void setup() {
        testTimedPlayback = createTimeframe(NAME, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME));
        playlist = createPlaylist("Test Playlist", "Test Playlist Desc", State.PUBLIC);

        testTimedPlaybackDTO = new TimedPlaybackDTO(ID, 1L, NAME, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME), playlist.getId());
        testTimedPlaybackCreateDTO = new TimedPlaybackCreateDTO(NAME, 1L, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME), playlist.getId());
    }

    @Test
    void testGetAllTimeframes() throws Exception {
        testTimedPlayback = createTimeframe(NAME, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME));
        Mockito.when(timeframeService.getAllTimedPlaybacks()).thenReturn(List.of(testTimedPlayback));
        Mockito.when(timeframeMapper.mapTo(testTimedPlayback)).thenReturn(testTimedPlaybackDTO);

        mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(ID))
                .andExpect(jsonPath("$[0].name").value(NAME))
                .andExpect(jsonPath("$[0].startTime").value(START_TIME))
                .andExpect(jsonPath("$[0].endTime").value(END_TIME));
    }

    @Test
    void testGetTimeframeById() throws Exception {
        testTimedPlayback = createTimeframe(NAME, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME));
        Mockito.when(timeframeService.getTimedPlayback(ID)).thenReturn(testTimedPlayback);
        Mockito.when(timeframeMapper.mapTo(testTimedPlayback)).thenReturn(testTimedPlaybackDTO);

        mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL + "/" + ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.startTime").value(START_TIME))
                .andExpect(jsonPath("$.endTime").value(END_TIME));
    }

    @Test
    void testGetTimeframeByIdNotFound() throws Exception {
        Long NEW_ID = 999L;
        Mockito.when(timeframeService.getTimedPlayback(NEW_ID)).thenThrow(new EntityNotFoundException("Timeframe with id " + NEW_ID + " not found."));

        mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL + "/" + NEW_ID))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateTimeframe() throws Exception {
        Mockito.when(timeframeCreateMapper.mapFrom(testTimedPlaybackCreateDTO)).thenReturn(testTimedPlayback);
        Mockito.when(timeframeService.saveTimedPlayback(testTimedPlayback)).thenReturn(testTimedPlayback);
        Mockito.when(timeframeMapper.mapTo(testTimedPlayback)).thenReturn(testTimedPlaybackDTO);

        mockMvc.perform(MockMvcRequestBuilders.post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testTimedPlaybackCreateDTO))
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.startTime").value(START_TIME))
                .andExpect(jsonPath("$.endTime").value(END_TIME));
    }

    @Test
    void testUpdateTimeframe() throws Exception {
        TimedPlayback updated = createTimeframe(NAME + " Updated", LocalTime.parse(START_TIME), LocalTime.parse(END_TIME));
        TimedPlaybackDTO updatedDTO = new TimedPlaybackDTO(ID, 1L, NAME, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME), 1L);
        Mockito.when(timeframeMapper.mapFrom(updatedDTO)).thenReturn(updated);
        Mockito.when(timeframeService.updateTimedPlayback(ID, updated)).thenReturn(updated);
        Mockito.when(timeframeMapper.mapTo(updated)).thenReturn(updatedDTO);

        mockMvc.perform(MockMvcRequestBuilders.put(BASE_URL + "/" + ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedDTO))
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.startTime").value(START_TIME))
                .andExpect(jsonPath("$.endTime").value(END_TIME));
    }

    @Test
    void testDeleteTimeframe() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete(BASE_URL + "/" + ID)
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isNoContent());

        Mockito.verify(timeframeService).deleteTimedPlayback(ID);
    }
}