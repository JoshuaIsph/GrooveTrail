package at.qe.skeleton.tests.raspberries;

import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.RaspberryService;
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
@WithMockUser(username = "admin", authorities = {"NET_ADMIN", "SYSTEM_ADMIN"})
class RaspberryServiceTest {

    @Autowired
    private RaspberryService raspberryService;

    @Autowired
    private ClusterService clusterService;

    private Cluster cluster;

    @BeforeEach
    void setUp() {
        cluster = clusterService.getCluster(1L);
    }

    Raspberry createValidRaspberry() {
        Raspberry raspberry = new Raspberry();
        raspberry.setAddress("192.168.1.100");
        raspberry.setCluster(cluster);
        return raspberry;
    }

    @Test
    void testSaveValidRaspberry() {
        Raspberry raspberry = createValidRaspberry();
        Raspberry saved = raspberryService.saveRaspberry(raspberry);

        assertNotNull(saved.getId());
        assertEquals("192.168.1.100", saved.getAddress());
        assertEquals(cluster.getId(), saved.getCluster().getId());
    }

    @Test
    void testSaveNullRaspberryThrows() {
        assertThrows(InvalidEntityException.class, () -> raspberryService.saveRaspberry(null));
    }

    @Test
    void testSaveRaspberryWithoutAddressThrows() {
        Raspberry raspberry = createValidRaspberry();
        raspberry.setAddress(null);
        assertThrows(InvalidEntityException.class, () -> raspberryService.saveRaspberry(raspberry));
    }

    @Test
    void testSaveRaspberryWithEmptyAddressThrows() {
        Raspberry raspberry = createValidRaspberry();
        raspberry.setAddress("");
        assertThrows(InvalidEntityException.class, () -> raspberryService.saveRaspberry(raspberry));
    }

    @Test
    void testSaveRaspberryWithoutClusterThrows() {
        Raspberry raspberry = createValidRaspberry();
        raspberry.setCluster(null);
        assertThrows(InvalidEntityException.class, () -> raspberryService.saveRaspberry(raspberry));
    }

    @Test
    void testUpdateRaspberryValid() {
        Raspberry original = raspberryService.saveRaspberry(createValidRaspberry());

        Raspberry update = createValidRaspberry();
        update.setAddress("192.168.1.101");

        Raspberry updated = raspberryService.updateRaspberry(original.getId(), update);
        assertEquals("192.168.1.101", updated.getAddress());
    }

    @Test
    void testUpdateRaspberryNotFoundThrows() {
        Raspberry update = createValidRaspberry();
        assertThrows(EntityNotFoundException.class, () -> raspberryService.updateRaspberry(99999L, update));
    }

    @Test
    void testGetRaspberryById() {
        Raspberry raspberry = raspberryService.saveRaspberry(createValidRaspberry());
        Raspberry fetched = raspberryService.getRaspberry(raspberry.getId());
        assertEquals(raspberry.getId(), fetched.getId());
    }

    @Test
    void testGetRaspberryByIdNotFoundThrows() {
        assertThrows(EntityNotFoundException.class, () -> raspberryService.getRaspberry(99999L));
    }

    @Test
    void testGetAllRaspberries() {
        Raspberry raspberry = raspberryService.saveRaspberry(createValidRaspberry());
        List<Raspberry> raspberries = raspberryService.getAllRaspberries();
        assertTrue(raspberries.contains(raspberry));
    }

    @Test
    void testGetRaspberriesByCluster() {
        Raspberry raspberry = raspberryService.saveRaspberry(createValidRaspberry());
        List<Raspberry> raspberries = raspberryService.getRaspberriesByCluster(cluster);
        assertTrue(raspberries.contains(raspberry));
    }

    @Test
    void testGetRaspberriesByClusterId() {
        Raspberry raspberry = raspberryService.saveRaspberry(createValidRaspberry());
        List<Raspberry> raspberries = raspberryService.getRaspberriesByCluster(cluster.getId());
        assertTrue(raspberries.contains(raspberry));
    }

    @Test
    void testGetSensorStationsByRaspberry() {
        Raspberry raspberry = raspberryService.getRaspberry(1L);
        List<SensorStation> stations = raspberryService.getSensorStationsByRaspberry(raspberry.getId());
        assertNotNull(stations);
    }

    @Test
    void testDeleteRaspberry() {
        Raspberry raspberry = raspberryService.saveRaspberry(createValidRaspberry());
        Long id = raspberry.getId();
        raspberryService.deleteRaspberry(id);
        assertThrows(EntityNotFoundException.class, () -> raspberryService.getRaspberry(id));
    }

    @Test
    void testDeleteRaspberryNotFoundThrows() {
        assertThrows(EntityNotFoundException.class, () -> raspberryService.deleteRaspberry(99999L));
    }
}
