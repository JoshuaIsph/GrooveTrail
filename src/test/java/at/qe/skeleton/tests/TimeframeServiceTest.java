package at.qe.skeleton.tests;

import at.qe.skeleton.exceptions.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.NetRepository;
import at.qe.skeleton.repositories.TimeframeRepository;
import at.qe.skeleton.services.TimeframeService;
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
@WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
public class TimeframeServiceTest {

    @Autowired
    private TimeframeService timeframeService;

    private static final String NAME = "Test Timeframe Name";
    private static final ModeType NIGHTMODE = ModeType.NIGHT;
    private static final ModeType TIMEDMODE = ModeType.TIMED;
    private static final LocalTime STARTTIME = LocalTime.of(10, 0);
    private static final LocalTime ENDTIME = LocalTime.of(12, 0);

    Timeframe nightTimeframe;
    Timeframe timedTimeframe;
    @Autowired
    private TimeframeRepository timeframeRepository;

    @Autowired
    private NetRepository netRepository;

    Timeframe createTimeframe(String name, ModeType type, LocalTime startTime, LocalTime endTime ) {
        Timeframe timeframe = new Timeframe();
        timeframe.setName(name);
        timeframe.setMode(type);
        timeframe.setStartTime(startTime);
        timeframe.setEndTime(endTime);
        return timeframeService.saveTimeframe(timeframe);
    }

    private void authenticateAs(String username, String... authorities) {
        List<org.springframework.security.core.GrantedAuthority> auths =
                Arrays.stream(authorities)
                        .map(role -> (org.springframework.security.core.GrantedAuthority) () -> role)
                        .toList();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, "password", auths)
        );
    }

    @BeforeEach
    void setup() {
        netRepository.findAll().forEach(net -> netRepository.delete(net));
        timeframeRepository.findAll().forEach(timeframe -> timeframeRepository.delete(timeframe));

        nightTimeframe = createTimeframe("Night Timeframe", ModeType.NIGHT, LocalTime.of(22, 0), LocalTime.of(6, 0));
        timedTimeframe = createTimeframe("Timed Timeframe", ModeType.TIMED, LocalTime.of(10, 0), LocalTime.of(12, 0));
    }

    @Test
    public void testSaveTimeframe() {
        Timeframe timeframe = createTimeframe(NAME, TIMEDMODE, STARTTIME, ENDTIME);
        Timeframe saved = timeframeService.saveTimeframe(timeframe);

        assertNotNull(saved.getId());
        assertEquals(NAME, saved.getName());
        assertEquals(TIMEDMODE, saved.getMode());
        assertEquals(STARTTIME, saved.getStartTime());
        assertEquals(ENDTIME, saved.getEndTime());

        Optional<Timeframe> fromDb = timeframeRepository.findById(saved.getId());
        assertTrue(fromDb.isPresent(), "Timeframe should exist in database");
    }

    @Test
    public void testSaveTimeframeEmptyName() {
        assertThrows(InvalidEntityException.class, () -> createTimeframe("", TIMEDMODE, STARTTIME, ENDTIME),
                "Expected exception for empty name");
    }

    @Test
    public void testSavePlaylistNoName() {
        assertThrows(InvalidEntityException.class, () -> createTimeframe(null, TIMEDMODE, STARTTIME, ENDTIME),
                "Expected exception for null name");
    }

    @Test
    public void testSaveTimeframeNoMode() {
        Timeframe emptyMode = createTimeframe(NAME, null, STARTTIME, ENDTIME);
        assertEquals(ModeType.TIMED, emptyMode.getMode(), "Mode should default to TIMED if not set");
    }

    @Test
    public void testSaveTimeframeNoStartTime() {
        assertThrows(InvalidEntityException.class, () -> createTimeframe(NAME, TIMEDMODE, null, ENDTIME),
                "Expected exception for null start time");
    }

    @Test
    public void testSaveTimeframeNoEndTime() {
        assertThrows(InvalidEntityException.class, () -> createTimeframe(NAME, TIMEDMODE, STARTTIME, null),
                "Expected exception for null end time");
    }

    @Test
    void testGetTimeframeById() {
        Optional<Timeframe> result = timeframeService.getTimeframe(nightTimeframe.getId());

        assertTrue(result.isPresent());
        assertEquals(nightTimeframe.getId(), result.get().getId());
        assertEquals(nightTimeframe.getName(), result.get().getName());
        assertEquals(nightTimeframe.getMode(), result.get().getMode());
        assertEquals(nightTimeframe.getStartTime(), result.get().getStartTime());
        assertEquals(nightTimeframe.getEndTime(), result.get().getEndTime());

        Optional<Timeframe> notFound = timeframeService.getTimeframe(9999L);
        assertFalse(notFound.isPresent(), "Non-existent timeframe should not be found");
    }

    @Test
    void testGetAllTimeframes() {
        List<Timeframe> timeframes = timeframeService.getAllTimeframes();
        assertEquals(2, timeframes.size());
        assertTrue(timeframes.stream()
                .anyMatch(tf -> tf.getId().equals(nightTimeframe.getId()) && tf.getMode() == ModeType.NIGHT));
        assertTrue(timeframes.stream()
                .anyMatch(tf -> tf.getId().equals(timedTimeframe.getId()) && tf.getMode() == ModeType.TIMED));
    }

    @Test
    void testUpdateTimeframe() {
        final String NAME_NEW = "Updated Timeframe Name";
        Timeframe existing = timeframeService.getTimeframe(nightTimeframe.getId())
                .orElseThrow();
        Timeframe newTimeframe = createTimeframe(NAME_NEW, TIMEDMODE, STARTTIME, ENDTIME);
        Timeframe updated = timeframeService.updateTimeframe(existing.getId(), newTimeframe);
        assertEquals(NAME_NEW, updated.getName());
        assertThrows(EntityNotFoundException.class, () -> {
            timeframeService.updateTimeframe(9999L, new Timeframe());
        }, "Should throw EntityNotFoundException for non-existent timeframe");
    }

    @Test
    public void testDeleteTimeframe() {
        Long id = nightTimeframe.getId();
        timeframeService.deleteTimeframe(id);
        Optional<Timeframe> deleted = timeframeService.getTimeframe(id);
        assertFalse(deleted.isPresent(), "Timeframe should not exist in database after deletion");
    }
}
