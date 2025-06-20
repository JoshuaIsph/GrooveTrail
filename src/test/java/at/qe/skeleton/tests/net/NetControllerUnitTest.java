package at.qe.skeleton.tests.net;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.mappers.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.NetService;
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

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "user1", authorities = { "NET_USER" })
public class NetControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NetService netService;
    @MockBean
    private NetMapper netMapper;
    @MockBean
    private NetCreateMapper netCreateMapper;

    @Autowired
    private ObjectMapper objectMapper;

    private Net testNet;
    private NetDTO testNetDTO;
    private NetCreateDTO testNetCreateDTO;
    private PlaylistDTO testPlaylistDTO;
    private UserxDTO memberDTO;

    private static final String BASE_URL = "/api/nets";
    private static final Long ID = 1L;
    private static final Long ID_MEMBER = 5L;
    private static final String NET_NAME = "Test Net";
    private static final String TIMED_NAME = "Timed Timeframe";
    private static final String NIGHT_NAME = "Night Timeframe";
    private static final String START_TIME = "10:00";
    private static final String END_TIME = "12:00";

    ModeConfig createModeConfig(ModeType mode, int timeout, TimedPlayback timed, TimedPlayback night) {
        ModeConfig config = new ModeConfig();
        config.setEcoTimeout(timeout);
        return config;
    }

    TimedPlayback createTimeframe(Long id, String name, ModeType type, LocalTime startTime, LocalTime endTime) {
        TimedPlayback timeframe = new TimedPlayback();
        timeframe.setId(id);
        timeframe.setName(name);
        timeframe.setStartTime(startTime);
        timeframe.setEndTime(endTime);
        return timeframe;
    }

    Net createNet(String name, Long id) {
        TimedPlayback timedTimeframe = createTimeframe(1L, TIMED_NAME, ModeType.TIMED, LocalTime.parse(START_TIME),
                LocalTime.parse(END_TIME));
        TimedPlayback nightTimeframe = createTimeframe(2L, NIGHT_NAME, ModeType.NIGHT, LocalTime.parse(START_TIME),
                LocalTime.parse(END_TIME));
        ModeConfig modeConfig = createModeConfig(ModeType.TIMED, 100, timedTimeframe, nightTimeframe);
        Net net = new Net();
        net.setId(id);
        net.setName(name);
        net.setModeConfig(modeConfig);
        net.setIsPlaying(true);
        return net;
    }

    @BeforeEach
    void setup() {
        testNet = createNet(NET_NAME, ID);
        ModeConfigDTO modeConfigDto = new ModeConfigDTO(100, true, true, LocalTime.parse(START_TIME),
                LocalTime.parse(END_TIME), List.of());
        testPlaylistDTO = new PlaylistDTO(1L, "Test", "Test", true, State.PUBLIC, null);
        testNetDTO = new NetDTO(1L, NET_NAME, modeConfigDto, testPlaylistDTO, testPlaylistDTO, true, null, null, null);
        testNetCreateDTO = new NetCreateDTO(NET_NAME, 1L);

        memberDTO = new UserxDTO(
                ID_MEMBER,
                1L,
                LocalDateTime.now(),
                1L,
                LocalDateTime.now(),
                "newuser",
                "New",
                "User",
                "newuser@example.com",
                "+123456789",
                true,
                Set.of(UserxRole.NET_USER));
    }

    @Test
    void testGetAllNets() throws Exception {
        Mockito.when(netService.getAllNets()).thenReturn(List.of(testNet));
        Mockito.when(netMapper.mapTo(testNet)).thenReturn(testNetDTO);

        mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(ID))
                .andExpect(jsonPath("$[0].name").value(NET_NAME));
    }

    @Test
    void testGetNetById() throws Exception {
        Mockito.when(netService.getNet(ID)).thenReturn(testNet);
        Mockito.when(netMapper.mapTo(testNet)).thenReturn(testNetDTO);

        mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL + "/" + ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.name").value(NET_NAME));
    }

    @Test
    void testGetNetByIdNotFound() throws Exception {
        Mockito.when(netService.getNet(999L)).thenThrow(new EntityNotFoundException("Net not found"));

        mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL + "/" + 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetMembersOfNetById() throws Exception {
        NetWithMembersDTO netWithMembersDTO = new NetWithMembersDTO(ID, NET_NAME, List.of(memberDTO));

        Mockito.when(netService.getNet(ID)).thenReturn(testNet);
        Mockito.when(netMapper.mapToWithMembers(testNet)).thenReturn(netWithMembersDTO);

        mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL + "/" + ID + "/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.name").value(NET_NAME))
                .andExpect(jsonPath("$.members").isArray())
                .andExpect(jsonPath("$.members[0].id").value(ID_MEMBER))
                .andExpect(jsonPath("$.members[0].username").value("newuser"));
    }

    @Test
    void testCreateNet() throws Exception {
        Mockito.when(netCreateMapper.mapFrom(testNetCreateDTO)).thenReturn(testNet);
        Mockito.when(netService.saveNet(testNet)).thenReturn(testNet);
        Mockito.when(netMapper.mapTo(testNet)).thenReturn(testNetDTO);

        mockMvc.perform(MockMvcRequestBuilders.post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testNetCreateDTO))
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.name").value(NET_NAME));
    }

    @Test
    void testUpdateNet() throws Exception {
        Mockito.when(netMapper.mapFrom(testNetDTO)).thenReturn(testNet);
        Mockito.when(netService.updateNet(ID, testNet)).thenReturn(testNet);
        Mockito.when(netMapper.mapTo(testNet)).thenReturn(testNetDTO);

        mockMvc.perform(MockMvcRequestBuilders.put(BASE_URL + "/" + ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testNetDTO))

                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID));
    }

    @Test
    void testAddMemberToNet() throws Exception {
        NetWithMembersDTO netWithMembersDTO = new NetWithMembersDTO(ID, NET_NAME, List.of(memberDTO));

        Mockito.when(netService.addMemberToNet(ID, ID_MEMBER)).thenReturn(testNet);
        Mockito.when(netMapper.mapToWithMembers(testNet)).thenReturn(netWithMembersDTO);

        mockMvc.perform(MockMvcRequestBuilders.post(BASE_URL + "/" + ID + "/members/" + ID_MEMBER)
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.name").value(NET_NAME))
                .andExpect(jsonPath("$.members[0].id").value(ID_MEMBER))
                .andExpect(jsonPath("$.members[0].username").value("newuser"));
    }

    @Test
    void testRemoveMemberFromNet() throws Exception {
        NetWithMembersDTO netWithMembersDTO = new NetWithMembersDTO(ID, NET_NAME, List.of());

        Mockito.when(netService.removeMemberFromNet(ID, ID_MEMBER)).thenReturn(testNet);
        Mockito.when(netMapper.mapToWithMembers(testNet)).thenReturn(netWithMembersDTO);

        mockMvc.perform(MockMvcRequestBuilders.delete(BASE_URL + "/" + ID + "/members/" + ID_MEMBER)
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.name").value(NET_NAME))
                .andExpect(jsonPath("$.members").isArray())
                .andExpect(jsonPath("$.members").isEmpty());
    }

    @Test
    void testDeleteNet() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete(BASE_URL + "/" + ID)
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isNoContent());

        Mockito.verify(netService).deleteNet(ID);
    }
}
