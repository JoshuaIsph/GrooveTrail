package at.qe.skeleton.tests;
/*
import at.qe.skeleton.model.ModeConfig;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.model.TimedPlayback;
import at.qe.skeleton.model.ModeType;
import at.qe.skeleton.repositories.NetRepository;
import at.qe.skeleton.repositories.TimedPlaybackRepository;
import at.qe.skeleton.services.ModeConfigService;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.TimedPlaybackService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
public class ModeConfigServiceTest {

    @Autowired
    private TimedPlaybackService timeframeService;

    private static final String NIGHT_NAME = "night";
    private static final String TIMED_NAME = "timed";
    @Autowired
    private TimedPlaybackRepository timeframeRepository;
    @Autowired
    private NetService netService;
    @Autowired
    private NetRepository netRepository;
    @Autowired
    private ModeConfigService modeConfigService;

    private final String START_TIME = "10:00";
    private final String END_TIME = "12:00";

    private Net testNet;

    ModeConfig createModeConfig(ModeType mode, int timeout, TimedPlayback timed, TimedPlayback night) {
        ModeConfig config = new ModeConfig();
        config.setActiveMode(mode);
        config.setEcoTimeout(timeout);
        config.setNightTimeframe(night);
        config.setSelectedTimedTimeframe(timed);
        return config;
    }

    TimedPlayback createTimeframe(String name, ModeType type, LocalTime startTime, LocalTime endTime) {
        TimedPlayback timeframe = new TimedPlayback();
        timeframe.setName(name);
        timeframe.setMode(type);
        timeframe.setStartTime(startTime);
        timeframe.setEndTime(endTime);
        return timeframeService.saveTimeframe(timeframe);
    }

    Net createNet(String name) {
        TimedPlayback timedTimeframe = createTimeframe(TIMED_NAME, ModeType.TIMED, LocalTime.parse(START_TIME),
                LocalTime.parse(END_TIME));
        TimedPlayback nightTimeframe = createTimeframe(NIGHT_NAME, ModeType.NIGHT, LocalTime.parse(START_TIME),
                LocalTime.parse(END_TIME));
        ModeConfig modeConfig = createModeConfig(ModeType.TIMED, 100, timedTimeframe, nightTimeframe);
        Net net = new Net();
        net.setName(name);
        net.setModeConfig(modeConfig);
        return netService.saveNet(net);
    }

    @BeforeEach
    void setup() {
        netRepository.findAll().forEach(net -> netRepository.delete(net));
        timeframeRepository.findAll().forEach(timeframe -> timeframeRepository.delete(timeframe));

        testNet = createNet("Test Net");
    }

    @Test
    void testUpdateModeConfig() {
        final String NAME_NEW_TIMED = "New Timed Timeframe";
        final String NAME_NEW_NIGHT = "New Night Timeframe";
        final int NEW_TIMEOUT = 300;

        ModeConfig existing = testNet.getModeConfig();
        TimedPlayback timed = createTimeframe(NAME_NEW_TIMED, ModeType.TIMED, LocalTime.parse(START_TIME),
                LocalTime.parse(END_TIME));
        TimedPlayback night = createTimeframe(NAME_NEW_NIGHT, ModeType.NIGHT, LocalTime.parse(START_TIME),
                LocalTime.parse(END_TIME));
        ModeConfig newConfig = createModeConfig(ModeType.TIMED, NEW_TIMEOUT, timed, night);
        ModeConfig updated = modeConfigService.updateModeConfig(existing, newConfig);

        assertEquals(NAME_NEW_TIMED, updated.getSelectedTimedTimeframe().getName());
        assertEquals(NAME_NEW_NIGHT, updated.getNightTimeframe().getName());
        assertEquals(NEW_TIMEOUT, updated.getEcoTimeout());
        assertEquals(ModeType.TIMED, updated.getActiveMode());
    }

    @Test
    void testUpdateActiveMode() {
        ModeConfig existing = testNet.getModeConfig();
        String newActiveMode = ModeType.NIGHT.name();
        ModeConfig updated = modeConfigService.updateActiveMode(existing, newActiveMode);
        assertEquals(TIMED_NAME, updated.getSelectedTimedTimeframe().getName());
        assertEquals(NIGHT_NAME, updated.getNightTimeframe().getName());
        assertEquals(newActiveMode, updated.getActiveMode().name());
    }
}
*/