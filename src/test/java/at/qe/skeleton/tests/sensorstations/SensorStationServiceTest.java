package at.qe.skeleton.tests.sensorstations;

import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@WithMockUser(username = "admin", authorities = {"NET_ADMIN"})
class SensorStationServiceTest {

    @Autowired
    private SensorStationService sensorStationService;

    @Autowired
    private RoomService roomService;

    @Autowired
    private RaspberryService raspberryService;

    @Autowired
    private BuildingService buildingService;

    private Room room;
    private Raspberry raspberry;

    @BeforeEach
    void setUp() {
        room = roomService.getRoom(2L);
        raspberry = raspberryService.getRaspberry(1L);
    }

    SensorStation createValidSensorStation() {
        SensorStation station = new SensorStation();
        station.setRoom(room);
        station.setRaspberry(raspberry);
        station.setMacAddress("AA:BB:CC:DD:EE:FF");
        return station;
    }

    @Test
    void testSaveSensorStationValid() {
        SensorStation station = createValidSensorStation();
        SensorStation saved = sensorStationService.saveSensorStation(station);
        assertNotNull(saved.getId());
        assertEquals("AA:BB:CC:DD:EE:FF", saved.getMacAddress());
        assertEquals(room, saved.getRoom());
    }

    @Test
    void testSaveSensorStationInvalidNull() {
        assertThrows(InvalidEntityException.class, () -> sensorStationService.saveSensorStation(null));
    }

    @Test
    void testSaveSensorStationMissingRaspberry() {
        SensorStation station = createValidSensorStation();
        station.setRaspberry(null);
        assertThrows(InvalidEntityException.class, () -> sensorStationService.saveSensorStation(station));
    }

    @Test
    void testSaveSensorStationMissingRoom() {
        SensorStation station = createValidSensorStation();
        station.setRoom(null);
        assertThrows(InvalidEntityException.class, () -> sensorStationService.saveSensorStation(station));
    }

    @Test
    void testSaveSensorStationInvalidMacFormat() {
        SensorStation station = createValidSensorStation();
        station.setMacAddress("INVALID");
        assertThrows(InvalidEntityException.class, () -> sensorStationService.saveSensorStation(station));
    }

    @Test
    void testGetSensorStationById() {
        SensorStation fetched = sensorStationService.getSensorStation(1L);
        assertEquals(1L, fetched.getId());
    }

    @Test
    void testGetSensorStationByIdNotFound() {
        assertThrows(EntityNotFoundException.class, () -> sensorStationService.getSensorStation(99999L));
    }

    @Test
    void testGetAllSensorStations() {
        SensorStation saved = sensorStationService.saveSensorStation(createValidSensorStation());
        List<SensorStation> stations = sensorStationService.getAllSensorStations();
        assertTrue(stations.contains(saved));
    }

    @Test
    void testUpdateSensorStationValid() {
        SensorStation original = sensorStationService.saveSensorStation(createValidSensorStation());
        SensorStation update = createValidSensorStation();
        update.setMacAddress("00:11:22:33:44:55");

        SensorStation updated = sensorStationService.updateSensorStation(original.getId(), update);
        assertEquals("00:11:22:33:44:55", updated.getMacAddress());
    }

    @Test
    void testUpdateSensorStationInvalidDataThrows() {
        SensorStation original = sensorStationService.saveSensorStation(createValidSensorStation());
        SensorStation update = createValidSensorStation();
        update.setMacAddress("invalid");

        assertThrows(InvalidEntityException.class, () -> sensorStationService.updateSensorStation(original.getId(), update));
    }

    @Test
    void testUpdateSensorStationNonExistentIdThrows() {
        SensorStation update = createValidSensorStation();
        assertThrows(EntityNotFoundException.class, () -> sensorStationService.updateSensorStation(99999L, update));
    }

    @Test
    void testDeleteSensorStation() {
        SensorStation station = sensorStationService.saveSensorStation(createValidSensorStation());
        Long id = station.getId();
        sensorStationService.deleteSensorStation(id);
        assertThrows(EntityNotFoundException.class, () -> sensorStationService.getSensorStation(id));
    }
}
