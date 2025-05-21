package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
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
    private static final String NAME = "Test Building";
    private static final String DESCRIPTION = "Test Building Description";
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
        building.setName(NAME);
        building.setDescription(DESCRIPTION);
        building.setAddress(ADDRESS);
        building = buildingService.saveBuilding(building);
        buildingId = building.getId();

        Room room = new Room();
        room.setBuilding(building);
        room.setName("Test Room");
        room.setDescription("Test Room Description");
        room.setModeConfig(new ModeConfig());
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
    BuildingCreateDTO dto = new BuildingCreateDTO(1L, NAME, DESCRIPTION, ADDRESS_NEW);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.description").value(DESCRIPTION))
                .andExpect(jsonPath("$.address").value(ADDRESS_NEW));
    }

    @Test
    void testCreateBuildingWithNoAdmin() throws Exception {
        authenticateAs("user2", "NET_USER");
        final String ADDRESS_NEW = "New Address";
        BuildingCreateDTO dto = new BuildingCreateDTO(1L, NAME, DESCRIPTION, ADDRESS_NEW);

        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testUpdateBuilding() throws Exception {
        final String ADDRESS_UPDATED = "Updated Address";

        BuildingCreateDTO updateDto = new BuildingCreateDTO(1L, NAME, DESCRIPTION, ADDRESS_UPDATED);

        mockMvc.perform(put(BASE_URL + "/" + buildingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(buildingId))
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.description").value(DESCRIPTION))
                .andExpect(jsonPath("$.address").value(ADDRESS_UPDATED));
    }

    @Test
    void testUpdateBuildingWithNoAdmin() throws Exception {
        authenticateAs("user2", "NET_USER");
        final String ADDRESS_UPDATED = "Updated Address";
        BuildingCreateDTO updateDto = new BuildingCreateDTO( 1L, NAME, DESCRIPTION, ADDRESS_UPDATED);

        mockMvc.perform(put(BASE_URL + "/" + buildingId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testAddRoomToBuilding() throws Exception {
        ModeConfigDTO modeConfigDTO = new ModeConfigDTO(100, false, false, LocalTime.parse("22:00:00"), LocalTime.parse("22:00:00"), List.of());
        RoomDTO roomDto = new RoomDTO(null, buildingId, "Test Room", "Test Room Description", modeConfigDTO);

        mockMvc.perform(post(BASE_URL + "/" + buildingId + "/rooms")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(roomDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(buildingId))
                .andExpect(jsonPath("$.rooms[0].id").value(roomId))
                .andExpect(jsonPath("$.rooms[0].name").value("Test Room"))
                .andExpect(jsonPath("$.rooms[0].description").value("Test Room Description"));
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
