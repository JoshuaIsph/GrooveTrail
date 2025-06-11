package at.qe.skeleton.tests;

import at.qe.skeleton.exceptions.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.NetRepository;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.TimedPlaybackRepository;
import at.qe.skeleton.services.*;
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

    private final String START_TIME = "10:00";
    private final String END_TIME = "12:00";

    private Net testNet;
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

    Net createNet(String name, ModeConfig modeConfig) {
        authenticateAs("admin", "SYSTEM_ADMIN");
        Userx user1 = userxService.getUserByUsername("user1"); // roles NET_ADMIN, NET_USER
        Userx user2 = userxService.getUserByUsername("user2"); // roles NET_USER
        Net net = new Net();
        net.setName(name);
        net.setModeConfig(modeConfig);
        net.setMembers(new HashSet<>(Set.of(user1, user2)));
        net.setDefaultPlaylist(createPlaylist("Default Playlist", "Default Playlist Description", State.PUBLIC));
        Net saved = netService.saveNet(net);
        authenticateAs("user1", "NET_USER");
        return saved;
    }

    ModeConfig createModeConfig(boolean eco, boolean night, int timeout, List<TimedPlayback> timed, LocalTime nightStartTime, LocalTime nightEndTime) {
        ModeConfig config = new ModeConfig();
        config.setEco(eco);
        config.setNightMode(night);
        config.setEcoTimeout(timeout);
        config.setNightStartTime(nightStartTime);
        config.setNightEndTime(nightEndTime);
        config.setAssignedTimedPlaybacks(timed);
        return config;
    }

    TimedPlayback createTimedPlayback(String name, LocalTime startTime, LocalTime endTime) {
        TimedPlayback timedPlayback = new TimedPlayback();
        timedPlayback.setNet(testNet);
        timedPlayback.setName(name);
        timedPlayback.setStartTime(startTime);
        timedPlayback.setEndTime(endTime);
        timedPlayback.setPlaylist(createPlaylist("Test Playlist", "Test Playlist Desc", State.PUBLIC));
        return timeframeService.saveTimedPlayback(timedPlayback);
    }

    @BeforeEach
    void setup() {
        netRepository.findAll().forEach(netRepository::delete);
        timedPlaybackRepository.findAll().forEach(timeframe -> timedPlaybackRepository.delete(timeframe));

        ModeConfig testConfig = createModeConfig(false, false, 100, new ArrayList<>(), LocalTime.parse(START_TIME), LocalTime.parse(END_TIME));
        testNet = createNet("Test Net", testConfig);
    }

    @Test
    void testGetModeConfig() {
        ModeConfig result = modeConfigService.getModeConfig(testNet.getModeConfig().getId());
        assertEquals(result.getId(), testNet.getModeConfig().getId());
    }

    @Test
    void testGetModeConfigDoesNotExist() {
        assertThrows(EntityNotFoundException.class, () -> modeConfigService.getModeConfig(9999L),
                "ModeConfig with id 9999 should not exist");
    }

    @Test
    void testSaveModeConfig() {
        ModeConfig saved = modeConfigService.saveModeConfig(testNet.getModeConfig());
        assertEquals(saved.getId(), testNet.getModeConfig().getId());
        assertEquals(saved.isNightMode(), testNet.getModeConfig().isNightMode());
        assertEquals(saved.isEco(), testNet.getModeConfig().isEco());
        assertEquals(saved.getEcoTimeout(), testNet.getModeConfig().getEcoTimeout());
        assertEquals(saved.getNightStartTime(), testNet.getModeConfig().getNightStartTime());
        assertEquals(saved.getNightEndTime(), testNet.getModeConfig().getNightEndTime());
        assertEquals(saved.getAssignedTimedPlaybacks().size(), testNet.getModeConfig().getAssignedTimedPlaybacks().size());
    }

    @Test
    void testSaveModeConfigNightValidationThrows() {
        assertThrows(InvalidEntityException.class,
                () -> modeConfigService.saveModeConfig(createModeConfig(false, true, 100, new ArrayList<>(), null, LocalTime.parse(END_TIME))),
                "ModeConfig with Nightmode active, but no start time should throw exception");
        assertThrows(InvalidEntityException.class,
                () -> modeConfigService.saveModeConfig(createModeConfig(false, true, 100, new ArrayList<>(), LocalTime.parse(START_TIME), null)),
                "ModeConfig with Nightmode active, but no end time should throw exception");
    }

    @Test
    @Transactional
    void testUpdateModeConfig() {
        ModeConfig newConfig = createModeConfig(true, true, 100, new ArrayList<>(), LocalTime.parse(START_TIME), LocalTime.parse(END_TIME));
        ModeConfig updated = modeConfigService.updateModeConfig(testNet.getModeConfig(), newConfig);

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
        modeConfigService.assignTimedPlayback(testNet.getModeConfig().getId(), timed);
        assertEquals(1, testNet.getModeConfig().getAssignedTimedPlaybacks().size());
        assertEquals(testNet.getModeConfig().getAssignedTimedPlaybacks().getFirst().getId(), timed.getId());
    }

    @Test
    @Transactional
    void testAssignAlreadyAssignedTimedPlaybacksToModeConfig() {

        TimedPlayback timed = createTimedPlayback(TIMED_NAME, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME));
        modeConfigService.assignTimedPlayback(testNet.getModeConfig().getId(), timed);
        assertThrows(InvalidEntityException.class,
                () -> modeConfigService.assignTimedPlayback(testNet.getModeConfig().getId(), timed),
        "Trying to assign a timed playback to a mode config that already has one assigned should throw exception");
    }

    @Test
    @Transactional
    void testUnassignTimedPlaybackFromModeConfig() {
        TimedPlayback timed = createTimedPlayback(TIMED_NAME, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME));
        modeConfigService.assignTimedPlayback(testNet.getModeConfig().getId(), timed);
        modeConfigService.unassignTimedPlayback(testNet.getModeConfig().getId(), timed);
        assertEquals(0, testNet.getModeConfig().getAssignedTimedPlaybacks().size());
    }

    @Test
    @Transactional
    void testUnassignNonAssignedTimedPlaybackFromModeConfig() {
        TimedPlayback timed = createTimedPlayback(TIMED_NAME, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME));
        assertThrows(InvalidEntityException.class,
                () -> modeConfigService.unassignTimedPlayback(testNet.getModeConfig().getId(), timed),
        "Trying to unassign a timed playback from a mode config that is not assigned should throw exception");
    }
}
