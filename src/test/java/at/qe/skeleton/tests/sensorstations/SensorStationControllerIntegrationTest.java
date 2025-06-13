package at.qe.skeleton.tests.sensorstations;

import at.qe.skeleton.dtos.SensorStationDTO;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.services.SensorStationService;
import at.qe.skeleton.mappers.SensorStationMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "admin", authorities = {"NET_ADMIN"})
class SensorStationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SensorStationService sensorStationService;

    @Autowired
    private SensorStationMapper sensorStationMapper;

    private final Long SENSOR_STATION_ID = 1L;

    @Test
    void testGetSensorStation() throws Exception {
        mockMvc.perform(get("/api/sensorStations/" + SENSOR_STATION_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(SENSOR_STATION_ID));
    }

    @Test
    void testGetAllSensorStations() throws Exception {
        mockMvc.perform(get("/api/sensorStations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(SENSOR_STATION_ID))
                .andExpect(jsonPath("$[0].roomId").value(1L))
                .andExpect(jsonPath("$[0].raspberryId").value(1L))
                .andExpect(jsonPath("$[0].macAddress").value("33:ff:a3:12:f4:a1"));
    }

    @Test
    void testGetSensorStationsByRaspberry() throws Exception {
        mockMvc.perform(get("/api/sensorStations/by-raspberry/" + 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(SENSOR_STATION_ID))
                .andExpect(jsonPath("$[0].roomId").value(1L))
                .andExpect(jsonPath("$[0].raspberryId").value(1L))
                .andExpect(jsonPath("$[0].macAddress").value("33:ff:a3:12:f4:a1"));
    }

    @Test
    void testUpdateSensorStation() throws Exception {
        SensorStation station = sensorStationService.getSensorStation(SENSOR_STATION_ID);
        station.setMacAddress("00:11:22:33:44:55");
        SensorStationDTO dto = sensorStationMapper.mapTo(station);

        mockMvc.perform(put("/api/sensorStations/" + SENSOR_STATION_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.macAddress").value("00:11:22:33:44:55"));
    }

    @Test
    void testDeleteSensorStation() throws Exception {
        mockMvc.perform(delete("/api/sensorStations/" + SENSOR_STATION_ID))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/sensorStations/" + SENSOR_STATION_ID))
                .andExpect(status().isNotFound());
    }
}
