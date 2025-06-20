package at.qe.skeleton.tests;

import at.qe.skeleton.exceptions.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.NetRepository;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.TimedPlaybackRepository;
import at.qe.skeleton.repositories.UserxRepository;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.TimedPlaybackService;
import at.qe.skeleton.services.UserxService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;

import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@WithMockUser(username = "user1", authorities = { "NET_ADMIN" })
public class TimedPlaybackServiceTest {

    @Autowired
    private TimedPlaybackService timedPlaybackService;

    @Autowired
    private TimedPlaybackRepository timedPlaybackRepository;

    @Autowired
    private PlaylistRepository playlistRepository;

    @Autowired
    private UserxRepository userxRepository;

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private NetService netService;

    @Autowired
    private UserxService userxService;

    @PersistenceContext
    private EntityManager entityManager;

    private static final String NAME = "Test TimedPlayback Name";
    private static final LocalTime STARTTIME = LocalTime.of(10, 0);
    private static final LocalTime ENDTIME = LocalTime.of(12, 0);

    private TimedPlayback nightTimedPlayback;
    private TimedPlayback timedTimedPlayback;
    private Playlist testPlaylist;
    private Userx testUser;
    @Autowired
    private NetRepository netRepository;

    Net createNet(String name, ModeConfig modeConfig) {
        authenticateAs("admin", "SYSTEM_ADMIN");
        Userx user1 = userxService.getUserByUsername("user1"); // roles NET_ADMIN, NET_USER
        Userx user2 = userxService.getUserByUsername("user2"); // roles NET_USER
        Net net = new Net();
        net.setName(name);
        net.setModeConfig(modeConfig);
        net.setMembers(new HashSet<>(Set.of(user1, user2)));
        net.setDefaultPlaylist(playlistService.getPlaylist(1L));
        Net saved = netService.saveNet(net);
        authenticateAs("user1", "NET_USER");
        return saved;
    }

    TimedPlayback createTimedPlayback(String name, LocalTime startTime, LocalTime endTime) {
        TimedPlayback timedPlayback = new TimedPlayback();
        timedPlayback.setNet(createNet("Test Net", new ModeConfig()));
        timedPlayback.setName(name);
        timedPlayback.setStartTime(startTime);
        timedPlayback.setEndTime(endTime);
        timedPlayback.setPlaylist(testPlaylist);
        return timedPlaybackService.saveTimedPlayback(timedPlayback);
    }

    private void authenticateAs(String username, String... authorities) {
        List<org.springframework.security.core.GrantedAuthority> auths = Arrays.stream(authorities)
                .map(role -> (org.springframework.security.core.GrantedAuthority) () -> role)
                .toList();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, "password", auths));
    }

    @BeforeEach
    void setup() {
        clearTables();
        // Get test user
        testUser = userxRepository.findFirstByUsername("admin")
                .orElseThrow(() -> new RuntimeException("Test user not found"));

        // Create test playlist
        testPlaylist = new Playlist();
        testPlaylist.setName("Test Playlist");
        testPlaylist.setOwner(testUser);
        testPlaylist = playlistRepository.save(testPlaylist);

        // Create test timed playbacks
        nightTimedPlayback = new TimedPlayback();
        nightTimedPlayback.setName("Night TimedPlayback");
        nightTimedPlayback.setNet(createNet("Test Net", new ModeConfig()));
        nightTimedPlayback.setStartTime(LocalTime.of(22, 0));
        nightTimedPlayback.setEndTime(LocalTime.of(6, 0));
        nightTimedPlayback.setPlaylist(testPlaylist);
        nightTimedPlayback = timedPlaybackRepository.save(nightTimedPlayback);

        timedTimedPlayback = new TimedPlayback();
        timedTimedPlayback.setName("Timed TimedPlayback");
        timedTimedPlayback.setNet(createNet("Test Net", new ModeConfig()));
        timedTimedPlayback.setStartTime(LocalTime.of(10, 0));
        timedTimedPlayback.setEndTime(LocalTime.of(12, 0));
        timedTimedPlayback.setPlaylist(testPlaylist);
        timedTimedPlayback = timedPlaybackRepository.save(timedTimedPlayback);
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
    public void testSaveTimedPlayback() {
        TimedPlayback timedPlayback = new TimedPlayback();
        timedPlayback.setName(NAME);
        timedPlayback.setNet(createNet("Test Net", new ModeConfig()));
        timedPlayback.setStartTime(STARTTIME);
        timedPlayback.setEndTime(ENDTIME);
        timedPlayback.setPlaylist(testPlaylist);

        TimedPlayback saved = timedPlaybackService.saveTimedPlayback(timedPlayback);

        assertNotNull(saved.getId());
        assertEquals(NAME, saved.getName());
        assertEquals(STARTTIME, saved.getStartTime());
        assertEquals(ENDTIME, saved.getEndTime());
        assertEquals(testPlaylist.getId(), saved.getPlaylist().getId());

        Optional<TimedPlayback> fromDb = timedPlaybackRepository.findById(saved.getId());
        assertTrue(fromDb.isPresent(), "TimedPlayback should exist in database");
    }

    @Test
    public void testSaveTimedPlaybackEmptyName() {
        TimedPlayback timedPlayback = new TimedPlayback();
        timedPlayback.setName("");
        timedPlayback.setNet(createNet("Test Net", new ModeConfig()));
        timedPlayback.setStartTime(STARTTIME);
        timedPlayback.setEndTime(ENDTIME);
        timedPlayback.setPlaylist(testPlaylist);

        assertThrows(InvalidEntityException.class, () -> timedPlaybackService.saveTimedPlayback(timedPlayback),
                "Expected exception for empty name");
    }

    @Test
    public void testSaveTimedPlaybackNoName() {
        TimedPlayback timedPlayback = new TimedPlayback();
        timedPlayback.setNet(createNet("Test Net", new ModeConfig()));
        // name not set
        timedPlayback.setStartTime(STARTTIME);
        timedPlayback.setEndTime(ENDTIME);
        timedPlayback.setPlaylist(testPlaylist);

        assertThrows(InvalidEntityException.class, () -> timedPlaybackService.saveTimedPlayback(timedPlayback),
                "Expected exception for null name");
    }

    @Test
    public void testSaveTimedPlaybackNoStartTime() {
        TimedPlayback timedPlayback = new TimedPlayback();
        timedPlayback.setNet(createNet("Test Net", new ModeConfig()));
        timedPlayback.setName(NAME);
        // startTime not set
        timedPlayback.setEndTime(ENDTIME);
        timedPlayback.setPlaylist(testPlaylist);

        assertThrows(InvalidEntityException.class, () -> timedPlaybackService.saveTimedPlayback(timedPlayback),
                "Expected exception for null start time");
    }

    @Test
    public void testSaveTimedPlaybackNoEndTime() {
        TimedPlayback timedPlayback = new TimedPlayback();
        timedPlayback.setName(NAME);
        timedPlayback.setStartTime(STARTTIME);
        // endTime not set
        timedPlayback.setPlaylist(testPlaylist);

        assertThrows(InvalidEntityException.class, () -> timedPlaybackService.saveTimedPlayback(timedPlayback),
                "Expected exception for null end time");
    }

    @Test
    public void testSaveTimedPlaybackNoPlaylist() {
        TimedPlayback timedPlayback = new TimedPlayback();

        timedPlayback.setName(NAME);
        timedPlayback.setNet(createNet("Test Net", new ModeConfig()));
        timedPlayback.setStartTime(STARTTIME);
        timedPlayback.setEndTime(ENDTIME);
        // playlist not set

        assertThrows(InvalidEntityException.class, () -> timedPlaybackService.saveTimedPlayback(timedPlayback),
                "Expected exception for null playlist");
    }

    @Test
    void testGetTimedPlaybackById() {
        TimedPlayback result = timedPlaybackService.getTimedPlayback(nightTimedPlayback.getId());

        assertEquals(nightTimedPlayback.getId(), result.getId());
        assertEquals(nightTimedPlayback.getName(), result.getName());
        assertEquals(nightTimedPlayback.getStartTime(), result.getStartTime());
        assertEquals(nightTimedPlayback.getEndTime(), result.getEndTime());
        assertEquals(nightTimedPlayback.getPlaylist().getId(), result.getPlaylist().getId());

        assertThrows(EntityNotFoundException.class, () -> timedPlaybackService.getTimedPlayback(9999L),
                "Non-existent timedPlayback should throw exception");
    }

    @Test
    void testGetAllTimedPlaybacks() {
        authenticateAs("admin", "SYSTEM_ADMIN");
        List<TimedPlayback> timedPlaybacks = timedPlaybackService.getAllTimedPlaybacks();
        assertEquals(2, timedPlaybacks.size());
        assertTrue(timedPlaybacks.stream()
                .anyMatch(tf -> tf.getId().equals(nightTimedPlayback.getId())));
        assertTrue(timedPlaybacks.stream()
                .anyMatch(tf -> tf.getId().equals(timedTimedPlayback.getId())));
    }

    @Test
    @Transactional
    void testUpdateTimedPlayback() {
        final String NAME_NEW = "Updated TimedPlayback Name";
        TimedPlayback existing = timedPlaybackService.getTimedPlayback(nightTimedPlayback.getId());

        TimedPlayback newTimedPlayback = new TimedPlayback();
        newTimedPlayback.setName(NAME_NEW);
        newTimedPlayback.setNet(existing.getNet());
        newTimedPlayback.setStartTime(STARTTIME);
        newTimedPlayback.setEndTime(ENDTIME);
        newTimedPlayback.setPlaylist(testPlaylist);

        TimedPlayback updated = timedPlaybackService.updateTimedPlayback(existing.getId(), newTimedPlayback);
        assertEquals(NAME_NEW, updated.getName());
        assertEquals(STARTTIME, updated.getStartTime());
        assertEquals(ENDTIME, updated.getEndTime());

        assertThrows(EntityNotFoundException.class, () -> {
            timedPlaybackService.updateTimedPlayback(9999L, new TimedPlayback());
        }, "Should throw EntityNotFoundException for non-existent timedPlayback");
    }

    @Test
    @Transactional
    public void testDeleteTimedPlayback() {
        Long id = nightTimedPlayback.getId();
        timedPlaybackService.deleteTimedPlayback(id);
        assertThrows(EntityNotFoundException.class, () -> timedPlaybackService.getTimedPlayback(id),
                "TimedPlayback should not exist and throw exception");
    }
}