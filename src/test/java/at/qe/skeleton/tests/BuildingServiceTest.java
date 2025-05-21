package at.qe.skeleton.tests;

import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.BuildingRepository;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.services.BuildingService;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.UserxService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
public class BuildingServiceTest {

    @Autowired
    private BuildingService buildingService;

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private NetService netService;

    @Autowired
    private UserxService userxService;

    @Autowired
    private PlaylistService playlistService;

    private static final String ADDRESS = "Test Address";
    private static final String NAME = "Test Building Name";
    private static final String DESCRIPTION = "Test Building Description";

    private Building testBuilding;
    private Long testBuildingId;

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

    Building createBuilding(String name, String description, String address) {
        Building building = new Building();
        building.setNet(createNet("Test Net", new ModeConfig()));
        building.setName(name);
        building.setDescription(description);
        building.setAddress(address);
        return buildingService.saveBuilding(building);
    }

    Room createRoom() {
        Room room = new Room();
        room.setBuilding(testBuilding);
        room.setName("Test Room");
        room.setDescription("Test Room Description");
        room.setModeConfig(new ModeConfig());
        return roomRepository.save(room);
    }

    private void authenticateAs(String username, String... authorities) {
        List<org.springframework.security.core.GrantedAuthority> auths =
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

        testBuilding = createBuilding(NAME, DESCRIPTION, ADDRESS);
        testBuildingId = testBuilding.getId();
    }

    @Test
    public void testCreateBuilding() {
        Building newBuilding = createBuilding(NAME, DESCRIPTION, ADDRESS);
        Building saved = buildingService.saveBuilding(newBuilding);

        assertNotNull(saved.getId());
        assertEquals(NAME, saved.getName());
        assertEquals(DESCRIPTION, saved.getDescription());
        assertEquals(ADDRESS, saved.getAddress());
    }

    @Test
    public void testCreateBuildingAsNonAdminThrows() {
        authenticateAs("user1", "NET_USER");
        assertThrows(AuthorizationDeniedException.class, () -> createBuilding(NAME, DESCRIPTION, ADDRESS));
    }

    @Test
    void testGetBuildingById() {
        Building result = buildingService.getBuilding(testBuildingId);
        assertEquals(NAME, result.getName());
        assertEquals(DESCRIPTION, result.getDescription());
        assertEquals(ADDRESS, result.getAddress());
    }

    @Test
    void testGetPlaylistByIdNotFound() {
        assertThrows(EntityNotFoundException.class, () -> buildingService.getBuilding(99999L));
    }

    @Test
    void testGetAllBuildings() {
        List<Building> buildings = buildingService.getAllBuildings();
        assertEquals(1, buildings.size());
    }

    @Test
    void testUpdateBuilding() {
        final String ADDRESS_UPDATED = "Updated Address";
        Building updated = createBuilding(NAME, DESCRIPTION, ADDRESS_UPDATED);
        assertEquals(NAME, updated.getName());
        assertEquals(DESCRIPTION, updated.getDescription());
        assertEquals(ADDRESS_UPDATED, updated.getAddress());
    }


    @Test
    @Transactional
    void testAddRoomToBuilding() {
        Room room = createRoom();
        Building updated = buildingService.addNewRoomToBuilding(testBuilding.getId(), room);

        assertNotNull(updated.getRooms());
        assertEquals(1, updated.getRooms().size());
        assertTrue(updated.getRooms().contains(room));
    }

    @Test
    void testAddRoomToBuildingNoAdminThrows() {
        Room room = createRoom();
        authenticateAs("user1", "NET_USER");
        assertThrows(AuthorizationDeniedException.class, () -> buildingService.addNewRoomToBuilding(testBuilding.getId(), room));
    }

    @Test
    @Transactional
    void testRemoveRoomFromBuilding() {
        Room room = createRoom();
        buildingService.addNewRoomToBuilding(testBuilding.getId(), room);
        Building withRoom = buildingService.getBuilding(testBuildingId);

        assertEquals(1, withRoom.getRooms().size());

        buildingService.removeRoomFromBuilding(testBuilding.getId(), room.getId());
        Building updated = buildingService.getBuilding(testBuildingId);

        assertFalse(updated.getRooms().contains(room));
    }

    @Test
    @Transactional
    void testRemoveRoomFromBuildingNoAdminThrows() {
        Room room = createRoom();
        buildingService.addNewRoomToBuilding(testBuilding.getId(), room);
        authenticateAs("user1", "NET_USER");
        assertThrows(AuthorizationDeniedException.class, () -> buildingService.removeRoomFromBuilding(testBuilding.getId(), room.getId()));
    }

    @Test
    public void testDeleteBuilding() {
        buildingService.deleteBuilding(testBuildingId);
        assertThrows(EntityNotFoundException.class, () -> buildingService.getBuilding(testBuildingId));
    }

    @Test
    public void testDeleteBuildingAsNonAdminThrows() {
        authenticateAs("user1", "NET_USER");
        assertThrows(AuthorizationDeniedException.class, () -> buildingService.deleteBuilding(testBuildingId));
    }
}
