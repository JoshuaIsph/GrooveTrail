package at.qe.skeleton.tests.raspberries;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.mappers.RaspberryCreateMapper;
import at.qe.skeleton.mappers.RaspberryMapper;
import at.qe.skeleton.mappers.RaspberrySyncMapper;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.model.State;
import at.qe.skeleton.services.RaspberryService;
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
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "admin", authorities = {"NET_ADMIN", "SYSTEM_ADMIN"})
class RaspberryControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RaspberryService raspberryService;

    @MockBean
    private RaspberryMapper raspberryMapper;

    @MockBean
    private RaspberrySyncMapper raspberrySyncMapper;

    @MockBean
    private RaspberryCreateMapper raspberryCreateMapper;

    private final Long ID = 1L;
    private final String ADDRESS = "192.168.8.20";

    private Raspberry raspberry;
    private RaspberryDTO raspberryDTO;
    private RaspberrySyncDTO raspberrySyncDTO;

    @BeforeEach
    void setUp() {
        Cluster cluster = new Cluster();
        cluster.setId(2L);

        raspberry = new Raspberry();
        raspberry.setId(ID);
        raspberry.setAddress(ADDRESS);
        raspberry.setCluster(cluster);

        SensorStationDTO sensorStationDTO = new SensorStationDTO(1L, "aa:bb:cc:dd:ee:ff", 2L, 1L);
        raspberryDTO = new RaspberryDTO(ID, 1L,ADDRESS, List.of(sensorStationDTO));
        ModeConfigDTO configDTO = new ModeConfigDTO(0, null, null, null, null, List.of());
        RaspberryRoomDTO roomDTO = new RaspberryRoomDTO(1L, 1L, "aa:bb:cc:dd:ee:ff", "Room Name", "Room Description", configDTO);
        PlaylistDTO playlistDTO = new PlaylistDTO(1L, "test", "test playlist", true, State.PUBLIC, List.of());
        raspberrySyncDTO = new RaspberrySyncDTO(1L, List.of(roomDTO), playlistDTO, playlistDTO);
    }

    @Test
    void testGetAllRaspberries() throws Exception {
        Mockito.when(raspberryService.getAllRaspberries()).thenReturn(List.of(raspberry));
        Mockito.when(raspberryMapper.mapTo(raspberry)).thenReturn(raspberryDTO);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/raspberries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(ID))
                .andExpect(jsonPath("$[0].ipAddress").value(ADDRESS))
                .andExpect(jsonPath("$[0].clusterId").value(1L));
    }

    @Test
    void testGetRaspberryById() throws Exception {
        Mockito.when(raspberryService.getRaspberry(ID)).thenReturn(raspberry);
        Mockito.when(raspberryMapper.mapTo(raspberry)).thenReturn(raspberryDTO);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/raspberries/" + ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.ipAddress").value(ADDRESS));
    }

    @Test
    void testGetRaspberryByIdNotFound() throws Exception {
        Mockito.when(raspberryService.getRaspberry(ID)).thenThrow(new EntityNotFoundException("Not found"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/raspberries/" + ID))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateRaspberry() throws Exception {
        Mockito.when(raspberryMapper.mapFrom(raspberryDTO)).thenReturn(raspberry);
        Mockito.when(raspberryService.updateRaspberry(ID, raspberry)).thenReturn(raspberry);
        Mockito.when(raspberryMapper.mapTo(raspberry)).thenReturn(raspberryDTO);

        mockMvc.perform(MockMvcRequestBuilders.put("/api/raspberries/" + ID)
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(raspberryDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.ipAddress").value(ADDRESS));
    }

    @Test
    void testUpdateRaspberryNotFound() throws Exception {
        Mockito.when(raspberryMapper.mapFrom(raspberryDTO)).thenReturn(raspberry);
        Mockito.when(raspberryService.updateRaspberry(ID, raspberry))
                .thenThrow(new EntityNotFoundException("Not found"));

        mockMvc.perform(MockMvcRequestBuilders.put("/api/raspberries/" + ID)
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(raspberryDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetRaspberrySync() throws Exception {
        Mockito.when(raspberryService.getRaspberry(ID)).thenReturn(raspberry);
        Mockito.when(raspberrySyncMapper.mapTo(raspberry)).thenReturn(raspberrySyncDTO);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/raspberries/" + ID + "/sync"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clusterId").value(1L))
                .andExpect(jsonPath("$.rooms").isArray())
                .andExpect(jsonPath("$.rooms[0].id").value(1L))
                .andExpect(jsonPath("$.rooms[0].sensorStationMacAddress").value("aa:bb:cc:dd:ee:ff"))
                .andExpect(jsonPath("$.rooms[0].name").value("Room Name"))
                .andExpect(jsonPath("$.rooms[0].description").value("Room Description"))
                .andExpect(jsonPath("$.rooms[0].modeConfig").exists())
                .andExpect(jsonPath("$.defaultPlaylist.id").value(1L))
                .andExpect(jsonPath("$.currentPlaylist.id").value(1L));
    }

    @Test
    void testGetRaspberrySyncNotFound() throws Exception {
        Mockito.when(raspberryService.getRaspberry(ID)).thenThrow(new EntityNotFoundException("Not found"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/raspberries/" + ID + "/sync"))
                .andExpect(status().isNotFound());
    }


    @Test
    void testDeleteRaspberry() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/raspberries/" + ID)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isNoContent());

        Mockito.verify(raspberryService).deleteRaspberry(ID);
    }

    @Test
    void testDeleteRaspberryNotFound() throws Exception {
        Mockito.doThrow(new EntityNotFoundException("Not found")).when(raspberryService).deleteRaspberry(ID);

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/raspberries/" + ID)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isNotFound());
    }
}
