package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.NetCreateDTO;
import at.qe.skeleton.model.ModeConfig;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.repositories.NetRepository;
import at.qe.skeleton.services.NetService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
public class NetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NetRepository netRepository;

    @Autowired
    private NetService netService;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String BASE_URL = "/api/nets";
    private static final String NAME = "Default";
    private Long testNetId;

    @BeforeEach
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void setup() {
        netRepository.findAll().forEach(net -> netService.deleteNet(net.getId()));

        Net net = new Net();
        net.setName(NAME);
        net.setModeConfig(new ModeConfig());
        Net saved = netRepository.save(net);
        testNetId = saved.getId();
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetAllNets() throws Exception {
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testNetId))
                .andExpect(jsonPath("$[0].name").value(NAME));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetNetById() throws Exception {
        mockMvc.perform(get(BASE_URL + "/" + testNetId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testNetId))
                .andExpect(jsonPath("$.name").value(NAME));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetNetByIdNotFound() throws Exception {
        mockMvc.perform(get(BASE_URL + "99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testCreateDefaultNet() throws Exception {
        final String NEW_NAME = "New Name";
        NetCreateDTO dto = new NetCreateDTO(NEW_NAME);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value(NEW_NAME));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testDeleteNet() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/" + testNetId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE_URL + testNetId))
                .andExpect(status().isNotFound());
    }
}
