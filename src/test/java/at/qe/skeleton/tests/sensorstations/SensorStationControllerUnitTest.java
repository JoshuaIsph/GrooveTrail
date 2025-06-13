package at.qe.skeleton.tests.sensorstations;

import at.qe.skeleton.dtos.SensorStationCreateDTO;
import at.qe.skeleton.dtos.SensorStationDTO;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.mappers.SensorStationCreateMapper;
import at.qe.skeleton.mappers.SensorStationMapper;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.services.RaspberryService;
import at.qe.skeleton.services.SensorStationService;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", authorities = {"NET_ADMIN"})
class SensorStationControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SensorStationService sensorStationService;

    @MockBean
    private RaspberryService raspberryService;

    @MockBean
    private SensorStationMapper sensorStationMapper;

    @MockBean
    private SensorStationCreateMapper sensorStationCreateMapper;

    private final Long ID = 1L;
    private final Long ROOM_ID = 2L;
    private final Long RASPBERRY_ID = 3L;

    private SensorStation sensorStation;
    private SensorStationDTO sensorStationDTO;
    private SensorStationCreateDTO sensorStationCreateDTO;

    @BeforeEach
    void setup() {
        Room room = new Room();
        room.setId(ROOM_ID);

        Raspberry raspberry = new Raspberry();
        raspberry.setId(RASPBERRY_ID);

        sensorStation = new SensorStation();
        sensorStation.setId(ID);
        sensorStation.setRoom(room);
        sensorStation.setRaspberry(raspberry);
        sensorStation.setMacAddress("aa:bb:cc:dd:ee:ff");

        sensorStationDTO = new SensorStationDTO(ID, "aa:bb:cc:dd:ee:ff", RASPBERRY_ID, ROOM_ID);
        sensorStationCreateDTO = new SensorStationCreateDTO("aa:bb:cc:dd:ee:ff", RASPBERRY_ID, ROOM_ID);
    }

    @Test
    void testGetAllSensorStations() throws Exception {
        Mockito.when(sensorStationService.getAllSensorStations()).thenReturn(List.of(sensorStation));
        Mockito.when(sensorStationMapper.mapTo(sensorStation)).thenReturn(sensorStationDTO);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/sensorStations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(ID))
                .andExpect(jsonPath("$[0].roomId").value(ROOM_ID))
                .andExpect(jsonPath("$[0].raspberryId").value(RASPBERRY_ID))
                .andExpect(jsonPath("$[0].macAddress").value("aa:bb:cc:dd:ee:ff"));
    }

    @Test
    void testGetSensorStationById() throws Exception {
        Mockito.when(sensorStationService.getSensorStation(ID)).thenReturn(sensorStation);
        Mockito.when(sensorStationMapper.mapTo(sensorStation)).thenReturn(sensorStationDTO);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/sensorStations/" + ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID));
    }

    @Test
    void testGetSensorStationByIdNotFound() throws Exception {
        Mockito.when(sensorStationService.getSensorStation(ID)).thenThrow(new EntityNotFoundException("Not found"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/sensorStations/" + ID))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateSensorStation() throws Exception {
        Mockito.when(sensorStationCreateMapper.mapFrom(sensorStationCreateDTO)).thenReturn(sensorStation);
        Mockito.when(sensorStationService.saveSensorStation(any())).thenReturn(sensorStation);
        Mockito.when(sensorStationMapper.mapTo(sensorStation)).thenReturn(sensorStationDTO);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/sensorStations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sensorStationCreateDTO))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID));
    }

    @Test
    void testUpdateSensorStation() throws Exception {
        Mockito.when(sensorStationMapper.mapFrom(sensorStationDTO)).thenReturn(sensorStation);
        Mockito.when(sensorStationService.updateSensorStation(ID, sensorStation)).thenReturn(sensorStation);
        Mockito.when(sensorStationMapper.mapTo(sensorStation)).thenReturn(sensorStationDTO);

        mockMvc.perform(MockMvcRequestBuilders.put("/api/sensorStations/" + ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sensorStationDTO))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID));
    }

    @Test
    void testDeleteSensorStation() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/sensorStations/" + ID)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isNoContent());

        Mockito.verify(sensorStationService).deleteSensorStation(ID);
    }

    @Test
    void testGetSensorStationsByRaspberry() throws Exception {
        Mockito.when(raspberryService.getSensorStationsByRaspberry(RASPBERRY_ID)).thenReturn(List.of(sensorStation));
        Mockito.when(sensorStationMapper.mapTo(sensorStation)).thenReturn(sensorStationDTO);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/sensorStations/by-raspberry/" + RASPBERRY_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(ID));
    }
}
