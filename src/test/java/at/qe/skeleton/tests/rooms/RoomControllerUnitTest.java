package at.qe.skeleton.tests.rooms;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.mappers.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.RoomService;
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

import java.util.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
class RoomControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RoomService roomService;

    @MockBean
    private RoomMapper roomMapper;

    @MockBean
    private RoomCreateMapper roomCreateMapper;

    @MockBean
    private SensorStationMapper sensorStationMapper;

    @Autowired
    private ObjectMapper objectMapper;



    private Room testRoom;
    private SensorStation testSensorStation;
    private RoomDTO testRoomDTO;
    private RoomCreateDTO testCreateRoomDTO;
    private SensorStationDTO testSensorStationDTO;

    private static final String BASE_URL = "/api/rooms";
    private static final Long ID = 1L;
    private static final String NAME = "Test Room Name";
    private static final String DESCRIPTION = "Test Room Description";
    private static final Long BUILDING_ID = 1L;
    private static final Long SENSOR_STATION_ID = 1L;
    private static final Long RASPBERRY_ID = 1L;



    @BeforeEach
    void setup() {
        testRoom = new Room();
        testRoom.setId(ID);
        testRoom.setName(NAME);
        testRoom.setDescription(DESCRIPTION);
        testRoom.setBuilding(new Building());

        testSensorStation = new SensorStation();
        testSensorStation.setId(SENSOR_STATION_ID);
        testSensorStation.setRaspberry(new Raspberry());
        testSensorStation.getRaspberry().setId(RASPBERRY_ID);
        testSensorStation.setRoom(testRoom);
        testRoom.setSensorStation(testSensorStation);

        ModeConfigDTO config = new ModeConfigDTO(null, false, false, null, null, List.of());

        testRoomDTO = new RoomDTO(ID, BUILDING_ID, SENSOR_STATION_ID, NAME, DESCRIPTION, config);
        testCreateRoomDTO = new RoomCreateDTO(NAME, DESCRIPTION);
        testSensorStationDTO = new SensorStationDTO(SENSOR_STATION_ID, "fe:ac:12:d4:ff:9b", RASPBERRY_ID, ID);
    }

    @Test
    void testGetRoomById() throws Exception {
        Mockito.when(roomService.getRoom(ID)).thenReturn(testRoom);
        Mockito.when(roomMapper.mapTo(testRoom)).thenReturn(testRoomDTO);

        mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL + "/" + ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.description").value(DESCRIPTION))
                .andExpect(jsonPath("$.buildingId").value(BUILDING_ID))
                .andExpect(jsonPath("$.sensorStationId").value(SENSOR_STATION_ID));
    }

    @Test
    void testGetRoomByIdNotFound() throws Exception {
        Mockito.when(roomService.getRoom(999L)).thenThrow(new EntityNotFoundException("Room not found"));

        mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL + "/" + 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetSensorStationOfRoom() throws Exception {
        Mockito.when(roomService.getSensorStationOfRoom(ID)).thenReturn(testSensorStation);
        Mockito.when(sensorStationMapper.mapTo(testSensorStation)).thenReturn(testSensorStationDTO);

        mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL + "/" + ID + "/sensorStation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.raspberryId").value(RASPBERRY_ID))
                .andExpect(jsonPath("$.macAddress").value("fe:ac:12:d4:ff:9b"))
                .andExpect(jsonPath("$.roomId").value(ID));

    }

    @Test
    void testGetRoomsWithoutSensorStationByNet() throws Exception {
        Mockito.when(roomService.getRoomsWithoutSensorStationByNet(1L)).thenReturn(List.of(testRoom));
        Mockito.when(roomMapper.mapTo(testRoom)).thenReturn(testRoomDTO);

        mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL + "/without-sensor-station/by-net/" + ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(ID))
                .andExpect(jsonPath("$[0].name").value(NAME))
                .andExpect(jsonPath("$[0].description").value(DESCRIPTION))
                .andExpect(jsonPath("$[0].buildingId").value(BUILDING_ID))
                .andExpect(jsonPath("$[0].sensorStationId").value(SENSOR_STATION_ID));

    }

    @Test
    void testUpdateRoom() throws Exception {
        Mockito.when(roomMapper.mapFrom(testRoomDTO)).thenReturn(testRoom);
        Mockito.when(roomService.updateRoom(ID, testRoom)).thenReturn(testRoom);
        Mockito.when(roomMapper.mapTo(testRoom)).thenReturn(testRoomDTO);

        mockMvc.perform(MockMvcRequestBuilders.put(BASE_URL + "/" + ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testRoomDTO))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID));
    }

    @Test
    void testToggleNightmode() throws Exception {
        Mockito.when(roomService.toggleNightmode(ID)).thenReturn(testRoom);
        Mockito.when(roomMapper.mapTo(testRoom)).thenReturn(testRoomDTO);

        mockMvc.perform(MockMvcRequestBuilders.patch(BASE_URL + "/" + ID + "/toggle-nightmode")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.description").value(DESCRIPTION))
                .andExpect(jsonPath("$.buildingId").value(BUILDING_ID))
                .andExpect(jsonPath("$.sensorStationId").value(SENSOR_STATION_ID));
    }

    @Test
    void testDeleteRoom() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete(BASE_URL + "/" + ID)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isNoContent());

        Mockito.verify(roomService).deleteRoom(ID);
    }
}
