package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.mappers.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.BuildingService;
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
import java.util.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
public class BuildingControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private BuildingService buildingService;
    @MockBean
    private BuildingMapper buildingMapper;
    @MockBean
    private BuildingCreateMapper buildingCreateMapper;
    @MockBean
    private RoomMapper roomMapper;

    @Autowired
    private ObjectMapper objectMapper;

    private Building testBuilding;
    private BuildingDTO buildingDTO;
    private BuildingCreateDTO buildingCreateDTO;

    private static final String BASE_URL = "/api/buildings";
    private static final Long ID = 1L;
    private static final String ADDRESS = "Test Address";
    private static final String START_TIME = "10:00:00";
    private static final String END_TIME = "12:00:00";


    Building createBuilding(String address) {
        Building building = new Building();
        building.setAddress(address);
        return building;
    }

    Room createRoom() {
        Room room = new Room();
        room.setBuilding(testBuilding);
        room.setNightModeEnabled(false);
        room.setNightStartTime(LocalTime.parse(START_TIME));
        room.setNightEndTime(LocalTime.parse(END_TIME));
        return room;
    }

    @BeforeEach
    void setup() {
        testBuilding = createBuilding(ADDRESS);
        buildingDTO = new BuildingDTO(ID, ADDRESS, List.of());
        buildingCreateDTO = new BuildingCreateDTO(ADDRESS);
    }

    @Test
    void testGetAllBuildings() throws Exception {
        Mockito.when(buildingService.getAllBuildings()).thenReturn(List.of(testBuilding));
        Mockito.when(buildingMapper.mapTo(testBuilding)).thenReturn(buildingDTO);

        mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(ID))
                .andExpect(jsonPath("$[0].address").value(ADDRESS));
    }

    @Test
    void testGetBuildingById() throws Exception {
        Mockito.when(buildingService.getBuilding(ID)).thenReturn(testBuilding);
        Mockito.when(buildingMapper.mapTo(testBuilding)).thenReturn(buildingDTO);

        mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL + "/" + ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.address").value(ADDRESS));
    }

    @Test
    void testGetBuildingByIdNotFound() throws Exception {
        Mockito.when(buildingService.getBuilding(999L)).thenThrow(new EntityNotFoundException("Building not found"));

        mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL + "/" + 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateBuilding() throws Exception {
        Mockito.when(buildingCreateMapper.mapFrom(buildingCreateDTO)).thenReturn(testBuilding);
        Mockito.when(buildingService.saveBuilding(testBuilding)).thenReturn(testBuilding);
        Mockito.when(buildingMapper.mapTo(testBuilding)).thenReturn(buildingDTO);

        mockMvc.perform(MockMvcRequestBuilders.post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildingCreateDTO))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.address").value(ADDRESS));
    }

    @Test
    void testUpdateBuilding() throws Exception {
        Mockito.when(buildingMapper.mapFrom(buildingDTO)).thenReturn(testBuilding);
        Mockito.when(buildingService.updateBuilding(ID, testBuilding)).thenReturn(testBuilding);
        Mockito.when(buildingMapper.mapTo(testBuilding)).thenReturn(buildingDTO);

        mockMvc.perform(MockMvcRequestBuilders.put(BASE_URL + "/" + ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildingDTO))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID));
    }

    @Test
    void testAddRoomToBuilding() throws Exception {

        Room room = createRoom();
        RoomDTO roomDTO = new RoomDTO(
                ID,
                false,
                LocalTime.parse(START_TIME),
            LocalTime.parse(END_TIME)
        );

        BuildingDTO buildingWithRoomDTO = new BuildingDTO(ID, ADDRESS, List.of(roomDTO));

        testBuilding.setRooms(List.of(room));

        Mockito.when(buildingService.addNewRoomToBuilding(ID, room)).thenReturn(testBuilding);
        Mockito.when(buildingMapper.mapTo(testBuilding)).thenReturn(buildingWithRoomDTO);
        Mockito.when(roomMapper.mapFrom(roomDTO)).thenReturn(room);


        mockMvc.perform(MockMvcRequestBuilders.post(BASE_URL + "/" + ID + "/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(roomDTO))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.address").value(ADDRESS))
                .andExpect(jsonPath("$.rooms").isArray())
                .andExpect(jsonPath("$.rooms[0].id").value(roomDTO.id()))
                .andExpect(jsonPath("$.rooms[0].nightModeEnabled").value(roomDTO.nightModeEnabled()))
                .andExpect(jsonPath("$.rooms[0].nightStartTime").value(START_TIME))
                .andExpect(jsonPath("$.rooms[0].nightEndTime").value(END_TIME));
    }

    @Test
    void testRemoveRoomFromBuilding() throws Exception {
        Long ID_ROOM = 1L;

        Mockito.when(buildingService.removeRoomFromBuilding(ID, ID_ROOM)).thenReturn(testBuilding);
        Mockito.when(buildingMapper.mapTo(testBuilding)).thenReturn(buildingDTO);

        mockMvc.perform(MockMvcRequestBuilders.delete(BASE_URL + "/" + ID + "/rooms/" + ID_ROOM)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.address").value(ADDRESS))
                .andExpect(jsonPath("$.rooms").isArray())
                .andExpect(jsonPath("$.rooms").isEmpty());
    }



    @Test
    void testDeleteBuilding() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete(BASE_URL + "/" + ID)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isNoContent());

        Mockito.verify(buildingService).deleteBuilding(ID);
    }
}
