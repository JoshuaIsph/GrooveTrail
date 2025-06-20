package at.qe.skeleton.tests;

import at.qe.skeleton.exceptions.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.NetRepository;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.TimedPlaybackRepository;
import at.qe.skeleton.services.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@WithMockUser(username = "user1", authorities = { "NET_ADMIN" })
public class ModeConfigServiceTest {

    @Autowired
    private TimedPlaybackService timeframeService;

    private static final String TIMED_NAME = "timed";
    @Autowired
    private TimedPlaybackRepository timedPlaybackRepository;
    @Autowired
    private NetRepository netRepository;
    @Autowired
    private ModeConfigService modeConfigService;
    @Autowired
    private PlaylistService playlistService;
    @Autowired
    private UserxService userxService;
    @Autowired
    private NetService netService;

    @PersistenceContext
    private EntityManager entityManager;

    private final String START_TIME = "10:00";
    private final String END_TIME = "12:00";

    private ModeConfig testConfig;
    @Autowired
    private PlaylistRepository playlistRepository;

    Playlist createPlaylist(String name, String description, State state) {
        Playlist playlist = new Playlist();
        playlist.setName(name);
        playlist.setDescription(description);
        playlist.setState(state);
        return playlistService.savePlaylist(playlist);
    }

    private void authenticateAs(String username, String... authorities) {
        List<GrantedAuthority> auths = Arrays.stream(authorities)
                .map(role -> (org.springframework.security.core.GrantedAuthority) () -> role)
                .toList();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, "password", auths));
    }

    ModeConfig createModeConfig(boolean eco, boolean night, int timeout, List<TimedPlayback> timed,
            LocalTime nightStartTime, LocalTime nightEndTime) {
        ModeConfig config = new ModeConfig();
        config.setEco(eco);
        config.setNightMode(night);
        config.setEcoTimeout(timeout);
        config.setNightStartTime(nightStartTime);
        config.setNightEndTime(nightEndTime);
        config.setAssignedTimedPlaybacks(timed);
        return modeConfigService.saveModeConfig(config);
    }

    TimedPlayback createTimedPlayback(String name, LocalTime startTime, LocalTime endTime) {
        TimedPlayback timedPlayback = new TimedPlayback();
        timedPlayback.setNet(netService.getNet(1L));
        timedPlayback.setName(name);
        timedPlayback.setStartTime(startTime);
        timedPlayback.setEndTime(endTime);
        timedPlayback.setPlaylist(createPlaylist("Test Playlist", "Test Playlist Desc", State.PUBLIC));
        return timeframeService.saveTimedPlayback(timedPlayback);
    }

    @BeforeEach
    void setup() {
        clearTables();
        testConfig = createModeConfig(false, false, 100, new ArrayList<>(), LocalTime.parse(START_TIME),
                LocalTime.parse(END_TIME));
        Net net = netService.getNet(1L);
        net.setModeConfig(testConfig);
        netRepository.save(net);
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
    void testGetModeConfig() {
        ModeConfig result = modeConfigService.getModeConfig(testConfig.getId());
        assertEquals(result.getId(), testConfig.getId());
    }

    @Test
    void testGetModeConfigDoesNotExist() {
        assertThrows(EntityNotFoundException.class, () -> modeConfigService.getModeConfig(9999L),
                "ModeConfig with id 9999 should not exist");
    }

    @Test
    void testSaveModeConfig() {
        ModeConfig saved = modeConfigService.saveModeConfig(testConfig);
        assertEquals(saved.getId(), testConfig.getId());
        assertEquals(saved.isNightMode(), testConfig.isNightMode());
        assertEquals(saved.isEco(), testConfig.isEco());
        assertEquals(saved.getEcoTimeout(), testConfig.getEcoTimeout());
        assertEquals(saved.getNightStartTime(), testConfig.getNightStartTime());
        assertEquals(saved.getNightEndTime(), testConfig.getNightEndTime());
        assertEquals(saved.getAssignedTimedPlaybacks().size(), testConfig.getAssignedTimedPlaybacks().size());
    }

    @Test
    void testSaveModeConfigNightValidationThrows() {
        assertThrows(InvalidEntityException.class,
                () -> modeConfigService.saveModeConfig(
                        createModeConfig(false, true, 100, new ArrayList<>(), null, LocalTime.parse(END_TIME))),
                "ModeConfig with Nightmode active, but no start time should throw exception");
        assertThrows(InvalidEntityException.class,
                () -> modeConfigService.saveModeConfig(
                        createModeConfig(false, true, 100, new ArrayList<>(), LocalTime.parse(START_TIME), null)),
                "ModeConfig with Nightmode active, but no end time should throw exception");
    }

    @Test
    @Transactional
    void testUpdateModeConfig() {
        ModeConfig newConfig = createModeConfig(true, true, 100, new ArrayList<>(), LocalTime.parse(START_TIME),
                LocalTime.parse(END_TIME));
        ModeConfig updated = modeConfigService.updateModeConfig(testConfig, newConfig);

        assertEquals(updated.isNightMode(), newConfig.isNightMode());
        assertEquals(updated.isEco(), newConfig.isEco());
        assertEquals(newConfig.getEcoTimeout(), updated.getEcoTimeout());
        assertEquals(newConfig.getNightStartTime(), updated.getNightStartTime());
        assertEquals(newConfig.getNightEndTime(), updated.getNightEndTime());
        assertEquals(newConfig.getAssignedTimedPlaybacks().size(), updated.getAssignedTimedPlaybacks().size());
    }

    @Test
    @Transactional
    void testAssignTimedPlaybacksToModeConfig() {
        TimedPlayback timed = createTimedPlayback(TIMED_NAME, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME));
        modeConfigService.assignTimedPlayback(testConfig.getId(), timed);
        assertEquals(1, testConfig.getAssignedTimedPlaybacks().size());
        assertEquals(testConfig.getAssignedTimedPlaybacks().getFirst().getId(), timed.getId());
    }

    @Test
    @Transactional
    void testAssignAlreadyAssignedTimedPlaybacksToModeConfig() {
        TimedPlayback timed = createTimedPlayback(TIMED_NAME, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME));
        modeConfigService.assignTimedPlayback(testConfig.getId(), timed);
        assertThrows(InvalidEntityException.class,
                () -> modeConfigService.assignTimedPlayback(testConfig.getId(), timed),
                "Trying to assign a timed playback to a mode config that already has one assigned should throw exception");
    }

    @Test
    @Transactional
    void testUnassignTimedPlaybackFromModeConfig() {
        TimedPlayback timed = createTimedPlayback(TIMED_NAME, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME));
        modeConfigService.assignTimedPlayback(testConfig.getId(), timed);
        modeConfigService.unassignTimedPlayback(testConfig.getId(), timed);
        assertEquals(0, testConfig.getAssignedTimedPlaybacks().size());
    }

    @Test
    @Transactional
    void testUnassignNonAssignedTimedPlaybackFromModeConfig() {
        TimedPlayback timed = createTimedPlayback(TIMED_NAME, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME));
        assertThrows(InvalidEntityException.class,
                () -> modeConfigService.unassignTimedPlayback(testConfig.getId(), timed),
                "Trying to unassign a timed playback from a mode config that is not assigned should throw exception");
    }
}
