package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.BuildingCreateDTO;
import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.BuildingRepository;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.services.BuildingService;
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
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
public class BuildingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private BuildingService buildingService;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String BASE_URL = "/api/buildings";
    private static final String ADDRESS = "Test Address";

    private Long buildingId;
    private Long roomId;

    private void authenticateAs(String username, String... authorities) {
        List<GrantedAuthority> auths =
                Arrays.stream(authorities)
                        .map(role -> (org.springframework.security.core.GrantedAuthority) () -> role)
                        .toList();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, "password", auths)
        );
    }

    @BeforeEach
    void setup() {
        buildingRepository.findAll().forEach(playlist -> buildingRepository.delete(playlist));
        roomRepository.findAll().forEach(song -> roomRepository.delete(song));

        Building building = new Building();
        building.setAddress(ADDRESS);
        building = buildingService.saveBuilding(building);
        buildingId = building.getId();

        Room room = new Room();
        room.setBuilding(building);
        room.setNightModeEnabled(false);
        room.setNightStartTime(LocalTime.of( 1, 1, 22, 0));
        room.setNightEndTime(LocalTime.of( 1, 2, 6, 0));
        room = roomRepository.save(room);
        roomId = room.getId();
    }

    @Test
    void testGetAllBuildings() throws Exception {
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(buildingId))
                .andExpect(jsonPath("$[0].address").value(ADDRESS));
    }

    @Test
    void testGetBuildingById() throws Exception {
        mockMvc.perform(get(BASE_URL + "/" + buildingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(buildingId))
                .andExpect(jsonPath("$.address").value(ADDRESS));
    }

    @Test
    void testGetBuildingByIdNotFound() throws Exception {
        mockMvc.perform(get(BASE_URL + "99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateBuilding() throws Exception {
        final String ADDRESS_NEW = "New Address";
        BuildingCreateDTO dto = new BuildingCreateDTO(ADDRESS_NEW);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.address").value(ADDRESS_NEW));
    }

    @Test
    void testCreateBuildingWithNoAdmin() throws Exception {
        authenticateAs("user2", "NET_USER");
        final String ADDRESS_NEW = "New Address";
        BuildingCreateDTO dto = new BuildingCreateDTO(ADDRESS_NEW);

        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testUpdateBuilding() throws Exception {
        final String ADDRESS_UPDATED = "Updated Address";

        BuildingCreateDTO updateDto = new BuildingCreateDTO(ADDRESS_UPDATED);

        mockMvc.perform(put(BASE_URL + "/" + buildingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(buildingId))
                .andExpect(jsonPath("$.address").value(ADDRESS_UPDATED));
    }

    @Test
    void testUpdateBuildingWithNoAdmin() throws Exception {
        authenticateAs("user2", "NET_USER");
        final String ADDRESS_UPDATED = "Updated Address";
        BuildingCreateDTO updateDto = new BuildingCreateDTO(ADDRESS_UPDATED);

        mockMvc.perform(put(BASE_URL + "/" + buildingId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testAddRoomToBuilding() throws Exception {

        RoomDTO roomDto = new RoomDTO(null, true, LocalTime.parse("22:00:00"), LocalTime.parse("06:00:00") );

        mockMvc.perform(post(BASE_URL + "/" + buildingId + "/rooms")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(roomDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(buildingId))
                .andExpect(jsonPath("$.rooms[1].nightModeEnabled").value(true))
                .andExpect(jsonPath("$.rooms[1].nightStartTime").value("22:00:00"))
                .andExpect(jsonPath("$.rooms[1].nightEndTime").value("06:00:00"));
    }

    @Test
    void testRemoveRoomFromBuilding() throws Exception {
        mockMvc.perform(post(BASE_URL + "/" + buildingId + "/rooms" + roomId));

        mockMvc.perform(delete(BASE_URL + "/" + buildingId + "/rooms/" + roomId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rooms").isArray())
                .andExpect(jsonPath("$.rooms.length()").value(0));
    }


    @Test
    void testDeleteBuilding() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/" + buildingId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE_URL + buildingId))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteBuildingWithNoAdmin() throws Exception {
        authenticateAs("user2", "NET_USER");
        mockMvc.perform(delete(BASE_URL + "/" + buildingId))
                .andExpect(status().isForbidden());
    }
}
