package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.mappers.TimeframeMapper;
import at.qe.skeleton.model.ModeType;
import at.qe.skeleton.model.Timeframe;
import at.qe.skeleton.services.TimeframeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
public class TimeframeControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TimeframeService timeframeService;
    @MockBean
    private TimeframeMapper timeframeMapper;

    private final Long ID = 1L;
    private final String NAME = "Test Timeframe";
    private final String MODE = "TIMED";
    private final String NIGHT = "NIGHT";
    private final String START_TIME = "10:00:00";
    private final String END_TIME = "12:00:00";
    private Timeframe testTimeframe;
    private Timeframe nightTimeframe;
    private TimeframeDTO timedTimeframeDTO;
    private TimeframeDTO nightTimeframeDTO;

    Timeframe createTimeframe(Long id, String name, String mode, String startTime, String endTime) {
        Timeframe timeframe = new Timeframe();
        timeframe.setId(id);
        timeframe.setName(name);
        timeframe.setMode(ModeType.valueOf(mode));
        timeframe.setStartTime(LocalTime.parse(startTime));
        timeframe.setEndTime(LocalTime.parse(endTime));
        return timeframe;
    }

    @BeforeEach
    void setup() {
        testTimeframe = createTimeframe(ID, NAME, MODE, START_TIME, END_TIME);
        nightTimeframe = createTimeframe(ID, NAME, NIGHT, START_TIME, END_TIME);

        timedTimeframeDTO = new TimeframeTimedDTO(ID, NAME, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME));
        nightTimeframeDTO = new TimeframeNightDTO(ID, NAME, LocalTime.parse(START_TIME), LocalTime.parse(END_TIME));
    }

    @Test
    void testGetAllTimeframes() throws Exception {
        Mockito.when(timeframeService.getAllTimeframes()).thenReturn(List.of(testTimeframe));
        Mockito.when(timeframeMapper.mapTo(testTimeframe)).thenReturn(timedTimeframeDTO);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/timeframes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(ID))
                .andExpect(jsonPath("$[0].name").value(NAME))
                .andExpect(jsonPath("$[0].mode").value(MODE))
                .andExpect(jsonPath("$[0].startTime").value(START_TIME))
                .andExpect(jsonPath("$[0].endTime").value(END_TIME));
    }

    @Test
    void testGetTimeframeById() throws Exception {
        Mockito.when(timeframeService.getTimeframe(1L)).thenReturn(Optional.of(testTimeframe));
        Mockito.when(timeframeMapper.mapTo(testTimeframe)).thenReturn(timedTimeframeDTO);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/timeframes/" + ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.mode").value(MODE))
                .andExpect(jsonPath("$.startTime").value(START_TIME))
                .andExpect(jsonPath("$.endTime").value(END_TIME));
    }

    @Test
    void testGetTimeframeByIdNotFound() throws Exception {
        Mockito.when(timeframeService.getTimeframe(999L)).thenReturn(Optional.empty());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/timeframes/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateTimeframe() throws Exception {
        Mockito.when(timeframeMapper.mapFrom(timedTimeframeDTO)).thenReturn(testTimeframe);
        Mockito.when(timeframeService.saveTimeframe(testTimeframe)).thenReturn(testTimeframe);
        Mockito.when(timeframeMapper.mapTo(testTimeframe)).thenReturn(timedTimeframeDTO);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/timeframes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(timedTimeframeDTO))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.mode").value(MODE))
                .andExpect(jsonPath("$.startTime").value(START_TIME))
                .andExpect(jsonPath("$.endTime").value(END_TIME));
    }

    @Test
    void testUpdateTimeframe() throws Exception {
        Mockito.when(timeframeMapper.mapFrom(nightTimeframeDTO)).thenReturn(nightTimeframe);
        Mockito.when(timeframeService.updateTimeframe(ID, nightTimeframe)).thenReturn(nightTimeframe);
        Mockito.when(timeframeMapper.mapTo(nightTimeframe)).thenReturn(nightTimeframeDTO);


        mockMvc.perform(MockMvcRequestBuilders.put("/api/timeframes/" + ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nightTimeframeDTO))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.mode").value(NIGHT))
                .andExpect(jsonPath("$.startTime").value(START_TIME))
                .andExpect(jsonPath("$.endTime").value(END_TIME));
    }

    @Test
    void testDeleteTimeframe() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/timeframes/" + ID)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isNoContent());

        Mockito.verify(timeframeService).deleteTimeframe(ID);
    }
}
