package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.BuildingCreateDTO;
import at.qe.skeleton.mappers.BuildingCreateMapper;
import at.qe.skeleton.mappers.BuildingUpdateMapper;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.BuildingRepository;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.services.BuildingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
public class BuildingServiceTest {

    @Autowired
    private BuildingService buildingService;

    @Autowired
    private BuildingCreateMapper buildingCreateMapper;

    @Autowired
    private BuildingUpdateMapper buildingUpdateMapper;

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private RoomRepository roomRepository;

    private static final String ADDRESS = "Test Address";

    Building building;

    @BeforeEach
    void setup() {
        buildingRepository.findAll().forEach(playlist -> buildingRepository.delete(playlist));
        roomRepository.findAll().forEach(song -> roomRepository.delete(song));

        building = new Building();
        building.setAddress(ADDRESS);
        buildingService.saveBuilding(building);
    }

    @Test
    public void testCreateBuilding() {
        String ADDRESS_NEW = "New Address";
        BuildingCreateDTO dto = new BuildingCreateDTO(ADDRESS_NEW);
        Building building = buildingCreateMapper.mapFrom(dto);
        Building saved = buildingService.saveBuilding(building);

        assertNotNull(saved.getId());
        assertEquals(ADDRESS_NEW, saved.getAddress());
    }

    @Test
    void testGetBuildingById() {
        Optional<Building> result = buildingService.getBuilding(building.getId());

        assertTrue(result.isPresent());
        assertEquals(ADDRESS, result.get().getAddress());
    }

    @Test
    void testGetPlaylistByIdNotFound() {
        Optional<Building> result = buildingService.getBuilding(99999L);

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllBuildings() {
        List<Building> buildings = buildingService.getAllBuildings();

        assertEquals(1, buildings.size());
    }

    @Test
    void testUpdateBuilding() {
        final String ADDRESS_UPDATED = "Updated Address";
        BuildingCreateDTO dto = new BuildingCreateDTO(ADDRESS_UPDATED);
        Building existing = buildingService.getBuilding(building.getId())
                .orElseThrow();
        Building updated = buildingService.saveBuilding(buildingUpdateMapper.update(existing, dto));

        assertEquals(ADDRESS_UPDATED, updated.getAddress());
    }

    Room createRoom() {
        Room room = new Room();
        room.setBuilding(building);
        room.setNightModeEnabled(false);
        room.setNightStartTime(LocalDateTime.of(2025, 1, 1, 22, 0));
        room.setNightEndTime(LocalDateTime.of(2025, 1, 2, 6, 0));
        return roomRepository.save(room);
    }

    @Test
    @Transactional
    void testAddRoomToBuilding() {
        Room room = createRoom();
        Building updated = buildingService.addRoomToBuilding(building.getId(), room.getId());

        assertNotNull(updated.getRooms());
        assertEquals(1, updated.getRooms().size());
        assertTrue(updated.getRooms().contains(room));
    }

    @Test
    @Transactional
    void testRemoveRoomFromBuilding() {
        Room room = createRoom();
        buildingService.addRoomToBuilding(building.getId(), room.getId());
        Building withRoom = buildingService.getBuilding(building.getId()).orElseThrow();

        assertEquals(1, withRoom.getRooms().size());

        buildingService.removeRoomFromBuilding(building.getId(), room.getId());
        Building updated = buildingService.getBuilding(building.getId()).orElseThrow();

        assertFalse(updated.getRooms().contains(room));
    }

    @Test
    public void testDeleteBuilding() {
        Building buildingDelete = buildingService.saveBuilding(buildingCreateMapper.mapFrom(new BuildingCreateDTO(ADDRESS)));
        Long id = buildingDelete.getId();

        buildingService.deleteBuilding(id);

        Optional<Building> loaded = buildingService.getBuilding(id);
        assertTrue(loaded.isEmpty());
    }
}
