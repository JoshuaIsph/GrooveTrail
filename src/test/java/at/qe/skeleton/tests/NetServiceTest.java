package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.NetDefaultCreateDTO;
import at.qe.skeleton.dtos.NetEcoCreateDTO;
import at.qe.skeleton.dtos.NetTimedCreateDTO;
import at.qe.skeleton.mappers.NetCreateMapper;
import at.qe.skeleton.mappers.NetUpdateMapper;
import at.qe.skeleton.model.EcoNet;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.model.TimedPlaybackNet;
import at.qe.skeleton.repositories.NetRepository;
import at.qe.skeleton.services.NetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class NetServiceTest {

    @Autowired
    private NetService netService;

    @Autowired
    private NetCreateMapper netCreateMapper;

    @Autowired
    private NetUpdateMapper netUpdateMapper;

    @Autowired
    private NetRepository netRepository;

    private static final String DEFAULT_NAME = "TestNet";
    private static final String ECO_NAME = "TestEcoNet";
    private static final String TIMED_NAME = "TestTimedPlaybackNet";
    Net defaultNet;
    EcoNet ecoNet;
    TimedPlaybackNet timedNet;

    @BeforeEach
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void setup() {
        for (Net net : netRepository.findAll()) {
            netRepository.delete(net);
        }

        defaultNet = new Net();
        defaultNet.setName(DEFAULT_NAME);

        ecoNet = new EcoNet();
        ecoNet.setName(ECO_NAME);
        ecoNet.setTimeoutDuration(Duration.ofSeconds(30));

        timedNet = new TimedPlaybackNet();
        timedNet.setName(TIMED_NAME);
        timedNet.setStartTime(Timestamp.from(Instant.now()));
        timedNet.setEndTime(Timestamp.from(Instant.now().plusSeconds(3600)));

        defaultNet = netRepository.save(defaultNet);
        ecoNet = netRepository.save(ecoNet);
        timedNet = netRepository.save(timedNet);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testCreateDefaultNet() {
        NetDefaultCreateDTO dto = new NetDefaultCreateDTO(DEFAULT_NAME);
        Net net = netCreateMapper.mapFrom(dto);
        Net saved = netService.saveNet(net);

        assertNotNull(saved.getId());
        assertEquals(DEFAULT_NAME, saved.getName());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testCreateEcoNet() {
        NetEcoCreateDTO dto = new NetEcoCreateDTO(DEFAULT_NAME, 5000);
        EcoNet ecoNet = (EcoNet) netService.saveNet(netCreateMapper.mapFrom(dto));

        assertNotNull(ecoNet.getId());
        assertEquals(Duration.ofMillis(5000), ecoNet.getTimeoutDuration());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testCreateTimedPlaybackNet() {
        Timestamp start = Timestamp.from(Instant.now());
        Timestamp end = Timestamp.from(Instant.now().plusSeconds(3600));
        NetTimedCreateDTO dto = new NetTimedCreateDTO(DEFAULT_NAME, start, end, null);
        TimedPlaybackNet net = (TimedPlaybackNet) netService.saveNet(netCreateMapper.mapFrom(dto));

        assertNotNull(net.getId());
        assertEquals(start, net.getStartTime());
        assertEquals(end, net.getEndTime());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetNetById() {
        Optional<Net> result = netService.getNet(ecoNet.getId());

        assertTrue(result.isPresent());
        assertEquals(ECO_NAME, result.get().getName());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetNetByIdNotFound() {
        Optional<Net> result = netService.getNet(99999L);

        assertTrue(result.isEmpty());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetAllNets() {
        List<Net> nets = netService.getAllNets();

        assertEquals(3, nets.size());
        assertTrue(nets.stream().anyMatch(n -> n.getName().equals(ECO_NAME)));
        assertTrue(nets.stream().anyMatch(n -> n.getName().equals(DEFAULT_NAME)));
        assertTrue(nets.stream().anyMatch(n -> n.getName().equals(TIMED_NAME)));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testUpdateDefaultNet() {
        final String NEW_NAME = "Updated Default";
        NetDefaultCreateDTO dto = new NetDefaultCreateDTO(NEW_NAME);
        Net existing = netService.getNet(defaultNet.getId())
                .orElseThrow();
        Net updated = netService.saveNet(netUpdateMapper.update(existing, dto));

        assertEquals(NEW_NAME, updated.getName());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testUpdateEcoNet() {
        final String NEW_NAME = "Updated Eco";
        NetEcoCreateDTO dto = new NetEcoCreateDTO(NEW_NAME, 45000);

        EcoNet existing = (EcoNet) netService.getNet(ecoNet.getId())
                .orElseThrow();

        EcoNet updated = (EcoNet) netUpdateMapper.update(existing, dto);
        updated = (EcoNet) netService.saveNet(updated);

        assertEquals(NEW_NAME, updated.getName());
        assertEquals(45000, updated.getTimeoutDuration().toMillis());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testUpdateTimedNet() {
        final String NEW_NAME = "Updated Timed";
        Timestamp newStart = Timestamp.from(Instant.now().plusSeconds(600));
        Timestamp newEnd = Timestamp.from(Instant.now().plusSeconds(7200));
        NetTimedCreateDTO dto = new NetTimedCreateDTO(NEW_NAME, newStart, newEnd, null);

        TimedPlaybackNet existing = (TimedPlaybackNet) netService.getNet(timedNet.getId())
                .orElseThrow();

        TimedPlaybackNet updated = (TimedPlaybackNet) netUpdateMapper.update(existing, dto);
        updated = (TimedPlaybackNet) netService.saveNet(updated);

        assertEquals(NEW_NAME, updated.getName());
        assertEquals(newStart, updated.getStartTime());
        assertEquals(newEnd, updated.getEndTime());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeleteNet() {
        Net net = netService.saveNet(netCreateMapper.mapFrom(new NetDefaultCreateDTO(DEFAULT_NAME)));
        Long id = net.getId();

        netService.deleteNet(id);

        Optional<Net> loaded = netService.getNet(id);
        assertTrue(loaded.isEmpty());
    }
}
