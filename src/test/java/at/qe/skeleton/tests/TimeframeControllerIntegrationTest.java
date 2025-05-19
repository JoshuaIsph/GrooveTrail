package at.qe.skeleton.tests;
/*
import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.TimedPlaybackRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
public class TimeframeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TimedPlaybackRepository timeframeRepository;

    private static final String BASE_URL = "/api/timeframes";
    private static final String NAME = "Test Playlist";
    private static final String START_TIME = "10:00:00";
    private static final String END_TIME = "11:00:00";
    private static final String MODE = "TIMED";

    private Long testTimeframeId;

    @BeforeEach
    @WithMockUser(username = "user1", authorities = { "NET_USER" })
    void setup() {
        timeframeRepository.findAll().forEach(timeframe -> timeframeRepository.delete(timeframe));

        TimedPlayback timeframe = new TimedPlayback();
        timeframe.setMode(ModeType.valueOf(MODE));
        timeframe.setName(NAME);
        timeframe.setStartTime(LocalTime.parse(START_TIME));
        timeframe.setEndTime(LocalTime.parse(END_TIME));
        TimedPlayback saved = timeframeRepository.save(timeframe);
        testTimeframeId = saved.getId();
    }

    @Test
    void testGetAllTimeframes() throws Exception {
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testTimeframeId))
                .andExpect(jsonPath("$[0].name").value(NAME))
                .andExpect(jsonPath("$[0].mode").value(MODE))
                .andExpect(jsonPath("$[0].startTime").value(START_TIME))
                .andExpect(jsonPath("$[0].endTime").value(END_TIME));
    }

    @Test
    void testGetTimeframeById() throws Exception {
        mockMvc.perform(get(BASE_URL + "/" + testTimeframeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testTimeframeId))
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.mode").value(MODE))
                .andExpect(jsonPath("$.startTime").value(START_TIME))
                .andExpect(jsonPath("$.endTime").value(END_TIME));
    }

    @Test
    void testGetTimeframeByIdNotFound() throws Exception {
        mockMvc.perform(get(BASE_URL + "99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateTimeframe() throws Exception {
        final String NAME_NEW = "New Name";
        TimeframeDTO dto = new TimeframeNightDTO(2L, NAME_NEW, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME));

        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value(NAME_NEW))
                .andExpect(jsonPath("$.mode").value(ModeType.NIGHT.toString()))
                .andExpect(jsonPath("$.startTime").value(START_TIME))
                .andExpect(jsonPath("$.endTime").value(END_TIME));
    }

    @Test
    void testUpdateTimeframe() throws Exception {
        final String UPDATED_NAME = "Updated Playlist Name";
        final String UPDATED_MODE = "NIGHT";

        TimeframeDTO updateDto = new TimeframeNightDTO(testTimeframeId, UPDATED_NAME, LocalTime.parse(START_TIME),
                LocalTime.parse(END_TIME));

        mockMvc.perform(put(BASE_URL + "/" + testTimeframeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testTimeframeId))
                .andExpect(jsonPath("$.name").value(UPDATED_NAME))
                .andExpect(jsonPath("$.mode").value(UPDATED_MODE))
                .andExpect(jsonPath("$.startTime").value(START_TIME))
                .andExpect(jsonPath("$.endTime").value(END_TIME));
    }

    @Test
    void testDeleteTimeframe() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/" + testTimeframeId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE_URL + testTimeframeId))
                .andExpect(status().isNotFound());
    }
}
*/