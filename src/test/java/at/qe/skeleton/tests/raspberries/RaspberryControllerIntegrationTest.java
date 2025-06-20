package at.qe.skeleton.tests.raspberries;

import at.qe.skeleton.dtos.RaspberryDTO;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.services.RaspberryService;
import at.qe.skeleton.mappers.RaspberryMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "admin", authorities = {"NET_ADMIN", "SYSTEM_ADMIN"})
class RaspberryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RaspberryService raspberryService;

    @Autowired
    private RaspberryMapper raspberryMapper;

    private final Long RASPBERRY_ID = 1L;

    @Test
    void testGetRaspberryById() throws Exception {
        mockMvc.perform(get("/api/raspberries/" + RASPBERRY_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(RASPBERRY_ID));
    }

    @Test
    void testGetRaspberryByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/raspberries/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetAllRaspberries() throws Exception {
        mockMvc.perform(get("/api/raspberries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(RASPBERRY_ID))
                .andExpect(jsonPath("$[0].ipAddress").exists())
                .andExpect(jsonPath("$[0].clusterId").exists());
    }

    @Test
    void testUpdateRaspberry() throws Exception {
        Raspberry raspberry = raspberryService.getRaspberry(RASPBERRY_ID);
        raspberry.setAddress("10.0.0.42");
        RaspberryDTO dto = raspberryMapper.mapTo(raspberry);

        mockMvc.perform(put("/api/raspberries/" + RASPBERRY_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ipAddress").value("10.0.0.42"));
    }

    @Test
    void testUpdateRaspberryNotFound() throws Exception {
        RaspberryDTO nonExistent = new RaspberryDTO(99999L, 1L, "10.0.0.99", java.util.Collections.emptyList());

        mockMvc.perform(put("/api/raspberries/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nonExistent)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetRaspberrySync() throws Exception {
        mockMvc.perform(get("/api/raspberries/" + RASPBERRY_ID + "/sync"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rooms").isArray())
                .andExpect(jsonPath("$.defaultPlaylist").exists())
                .andExpect(jsonPath("$.currentPlaylist").doesNotExist());
    }

    @Test
    void testGetRaspberrySyncNotFound() throws Exception {
        mockMvc.perform(get("/api/raspberries/99999/sync"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteRaspberry() throws Exception {
        mockMvc.perform(delete("/api/raspberries/" + RASPBERRY_ID))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/raspberries/" + RASPBERRY_ID))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteRaspberryNotFound() throws Exception {
        mockMvc.perform(delete("/api/raspberries/99999"))
                .andExpect(status().isNotFound());
    }
}
