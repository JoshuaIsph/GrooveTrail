package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import at.qe.skeleton.services.BuildingService;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.UserxService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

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
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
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

    @Autowired
    private NetService netService;

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private UserxService userxService;

    @PersistenceContext
    private EntityManager entityManager;

    private static final String BASE_URL = "/api/buildings";
    private static final String NAME = "Test Building";
    private static final String DESCRIPTION = "Test Building Description";
    private static final String ADDRESS = "Test Address";

    private Long buildingId;
    private Long roomId;

    private void authenticateAs(String username, String... authorities) {
        List<GrantedAuthority> auths = Arrays.stream(authorities)
                .map(role -> (org.springframework.security.core.GrantedAuthority) () -> role)
                .toList();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, "password", auths));
    }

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
        net.setMembers(new HashSet<>(Set.of(user1, user2)));
        net.setDefaultPlaylist(createPlaylist("Default Playlist", "Default Playlist Description", State.PUBLIC));
        return netService.saveNet(net);
    }

    @BeforeEach
    void setup() {
        clearTables();
        buildingRepository.findAll().forEach(playlist -> buildingRepository.delete(playlist));
        roomRepository.findAll().forEach(song -> roomRepository.delete(song));

        Building building = new Building();
        building.setNet(createNet("Test Net", new ModeConfig()));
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

    private void clearTables() {
        // Use native queries to delete data in the correct order
        entityManager.createNativeQuery("DELETE FROM sensor_station").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM raspberry").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM mode_config_assigned_timed_playbacks").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM timed_playback").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM cluster").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM net WHERE name = 'testNet'").executeUpdate();
        entityManager.createNativeQuery(
                "DELETE FROM playlist WHERE name = 'testPlaylist' OR name = 'secondPlaylist'")
                .executeUpdate();
        // Delete mode configs that aren't referenced anymore
        entityManager.createNativeQuery(
                "DELETE FROM mode_config WHERE id NOT IN (SELECT mode_config_id FROM cluster WHERE mode_config_id IS NOT NULL) AND id NOT IN (SELECT mode_config_id FROM net WHERE mode_config_id IS NOT NULL) AND id NOT IN (SELECT mode_config_id FROM room WHERE mode_config_id IS NOT NULL) AND id NOT IN (SELECT parent_id FROM mode_config WHERE parent_id IS NOT NULL)")
                .executeUpdate();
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
        mockMvc.perform(get(BASE_URL + "/99999"))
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
        BuildingCreateDTO updateDto = new BuildingCreateDTO(1L, NAME, DESCRIPTION, ADDRESS_UPDATED);

        mockMvc.perform(put(BASE_URL + "/" + buildingId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testAddRoomToBuilding() throws Exception {
        ModeConfigDTO modeConfigDTO = new ModeConfigDTO(100, false, false, LocalTime.parse("22:00:00"),
                LocalTime.parse("22:00:00"), List.of());
        RoomCreateDTO roomDto = new RoomCreateDTO("Test Room", "Test Room Description");

        mockMvc.perform(post(BASE_URL + "/" + buildingId + "/rooms")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(roomDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(buildingId))
                .andExpect(jsonPath("$.rooms").exists());
    }

    @Test
    void testDeleteBuilding() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/" + buildingId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE_URL + "/" + buildingId))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteBuildingWithNoAdmin() throws Exception {
        authenticateAs("user2", "NET_USER");
        mockMvc.perform(delete(BASE_URL + "/" + buildingId))
                .andExpect(status().isForbidden());
    }
}
