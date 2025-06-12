package at.qe.skeleton.tests.rooms;

import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static at.qe.skeleton.tests.utils.TestSecurityUtils.authenticateAs;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@WithMockUser(username = "admin", authorities = {"NET_ADMIN"})
class RoomServiceTest {

    @Autowired
    private RoomService roomService;

    private static final String NAME = "Test Room Name";
    private static final String DESCRIPTION = "Test Room Description";
    @Autowired
    private BuildingService buildingService;

    Room createRoom(String name, ModeConfig modeConfig, Building building) {
        Room room = new Room();
        room.setName(name);
        room.setDescription(DESCRIPTION);
        room.setModeConfig(modeConfig);
        room.setBuilding(building);
        return room;
    }

    @Test
    void testCreateRoom() {
        Room newRoom = roomService.saveRoom(createRoom(NAME, new ModeConfig(), buildingService.getBuilding(1L)));

        assertNotNull(newRoom.getId());
        assertEquals(NAME, newRoom.getName());
        assertEquals(DESCRIPTION, newRoom.getDescription());
    }

    @Test
    void testCreateRoomNoBuildingThrows() {
        Room newRoom = createRoom(NAME, new ModeConfig(), null);
        assertThrows(InvalidEntityException.class, () -> roomService.saveRoom(newRoom));
    }

    @Test
    void testCreateRoomNoNameThrows() {
        Room newRoom = createRoom(null, new ModeConfig(), buildingService.getBuilding(1L));
        assertThrows(InvalidEntityException.class, () -> roomService.saveRoom(newRoom));
    }

    @Test
    void testCreateRoomNoModeConfigThrows() {
        Room newRoom = createRoom(NAME, null, buildingService.getBuilding(1L));
        assertThrows(InvalidEntityException.class, () -> roomService.saveRoom(newRoom));
    }

    @Test
    void testCreateRoomNoNetAdminThrows() {
        authenticateAs("user1", "NET_USER");
        Room newRoom = createRoom(NAME, new ModeConfig(), buildingService.getBuilding(1L));
        assertThrows(AuthorizationDeniedException.class, () -> roomService.saveRoom(newRoom));
    }

    @Test
    void testGetRoomById() {
        Room result = roomService.getRoom(1L);
        assertEquals(NAME, result.getName());
        assertEquals(DESCRIPTION, result.getDescription());
        assertEquals(buildingService.getBuilding(1L), result.getBuilding());
    }

    @Test
    void testGetRoomByIdNotFound() {
        assertThrows(EntityNotFoundException.class, () -> roomService.getRoom(99999L));
    }

    @Test
    void testGetAllRooms() {
        List<Room> rooms = roomService.getAllRooms();
        assertEquals(4, rooms.size());
        assertEquals(NAME, rooms.getFirst().getName());
        assertEquals(DESCRIPTION, rooms.getFirst().getDescription());
        assertEquals(buildingService.getBuilding(1L), rooms.getFirst().getBuilding());
    }

    @Test
    void testGetRoomsWithoutSensorStationByNet() {
        List<Room> rooms = roomService.getRoomsWithoutSensorStationByNet(1L);
        assertEquals(3, rooms.size());
        assertEquals(2, rooms.getFirst().getId());
    }

    @Test
    void testGetSensorStationOfRoom() {
        SensorStation station = roomService.getSensorStationOfRoom(1L);
        assertEquals(1L, station.getId());
    }

    @Test
    void testGetSensorStationOfRoomWithoutStation() {
        assertThrows(EntityNotFoundException.class, () -> roomService.getSensorStationOfRoom(4L));
    }

    @Test
    void testUpdateRoom() {
        final String NAME_UPDATED = "Updated Room Name";
        Room updated = roomService.saveRoom(createRoom(NAME_UPDATED, new ModeConfig(), buildingService.getBuilding(2L)));
        assertEquals(NAME_UPDATED, updated.getName());
        assertEquals(DESCRIPTION, updated.getDescription());
    }

    @Test
    void testUpdateRoomAsNonNetAdminThrows() {
        authenticateAs("user1", "NET_USER");
        Room updated = createRoom(NAME, new ModeConfig(), buildingService.getBuilding(2L));
        assertThrows(AuthorizationDeniedException.class, () -> roomService.saveRoom(updated));
    }

    @Test
    void testToggleNightModeOfRoom() {
        Room room = roomService.getRoom(1L);
        assertNull(room.getModeConfig().isNightMode());
        roomService.toggleNightmode(1L);
        Room updated = roomService.getRoom(1L);
        assertTrue(updated.getModeConfig().isNightMode());
        roomService.toggleNightmode(1L);
        Room updated2 = roomService.getRoom(1L);
        assertFalse(updated2.getModeConfig().isNightMode());
    }

    @Test
    void testDeleteRoom() {
        roomService.deleteRoom(3L);
        assertThrows(EntityNotFoundException.class, () -> roomService.getRoom(3L));
    }

    @Test
    void testDeleteRoomAsNonNetAdminThrows() {
        authenticateAs("user1", "NET_USER");
        Room room = roomService.getRoom(1L);
        assertThrows(AuthorizationDeniedException.class, () -> roomService.deleteRoom(room.getId()));
        authenticateAs("admin", "SYSTEM_ADMIN");
        assertThrows(AuthorizationDeniedException.class, () -> roomService.deleteRoom(room.getId()));
    }
}
