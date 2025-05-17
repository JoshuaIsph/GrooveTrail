package at.qe.skeleton.tests;

import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import at.qe.skeleton.services.NetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
public class NetServiceTest {

    @Autowired
    private NetService netService;
    @Autowired
    private NetRepository netRepository;

    private static final String NAME = "Test Net";
    private Net testNet;

    Net createNet(String name, ModeConfig modeConfig) {
        Net net = new Net();
        net.setName(name);
        net.setModeConfig(modeConfig);
        return netService.saveNet(net);
    }

    @BeforeEach
    void setup() {
        netRepository.findAll().forEach(net -> netRepository.delete(net));

        testNet = createNet("Test Net", new ModeConfig());
    }

    @Test
    public void testSaveNet() {
        Net net = createNet(NAME, new ModeConfig());

        assertNotNull(net.getId());
        assertEquals(NAME, net.getName());

        Optional<Net> fromDb = netRepository.findById(net.getId());
        assertTrue(fromDb.isPresent(), "Net should exist in database");
    }

    @Test
    public void testSaveNetEmptyName() {
        assertThrows(InvalidEntityException.class, () -> createNet("", new ModeConfig()),
                "Expected exception for empty name");
    }

    @Test
    public void testSaveNetNoName() {
        assertThrows(InvalidEntityException.class, () -> createNet(null, new ModeConfig()),
                "Expected exception for null name");
    }

    @Test
    public void testSaveNetNoModeConfig() {
         assertThrows(InvalidEntityException.class, () -> createNet(NAME, null),
                "Expected exception for null modeConfig");
    }

    @Test
    void testGetNetById() {
        Optional<Net> result = netService.getNet(testNet.getId());

        assertTrue(result.isPresent());
        assertEquals(testNet.getId(), result.get().getId());
        assertEquals(testNet.getName(), result.get().getName());

        Optional<Net> notFound = netService.getNet(9999L);
        assertFalse(notFound.isPresent(), "Non-existent net should not be found");
    }

    @Test
    void testGetAllNets() {
        assertEquals(1, netService.getAllNets().size());
        assertEquals(testNet.getId(), netService.getAllNets().get(0).getId());
        assertEquals(testNet.getName(), netService.getAllNets().get(0).getName());
    }

    @Test
    void testUpdateNet() {
        final String NAME_NEW = "Updated Net Name";
        Net existing = netService.getNet(testNet.getId())
                .orElseThrow();
        Net newNet = createNet(NAME_NEW, new ModeConfig());
        Net updated = netService.updateNet(existing.getId(), newNet);
    }

    @Test
    public void testDeleteNet() {
        Long id = testNet.getId();
        netService.deleteNet(id);
        Optional<Net> loaded = netService.getNet(id);
        assertTrue(loaded.isEmpty());
    }
}
