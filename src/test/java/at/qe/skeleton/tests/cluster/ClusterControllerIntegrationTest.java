package at.qe.skeleton.tests.cluster;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.ClusterRepository;
import at.qe.skeleton.services.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
public class ClusterControllerIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  // Constants for test data IDs
  private static final Long BASE_CLUSTER_ID = 10L;
  private static final Long ECO_CLUSTER_ID = 11L;
  private static final Long TIMED_CLUSTER_ID = 12L;
  private static final Long BASE_RASPBERRY_ID = 10L;
  private static final Long ECO_RASPBERRY_ID = 11L;
  private static final Long TIMED_RASPBERRY_ID = 12L;
  private static final Long TIMED_PLAYBACK_ID = 10L;
  private static final Long NET_ID = 1L;
  private static final Long PLAYLIST_ID = 1L;

  @BeforeEach
  public void setUp() {
    objectMapper.registerModule(new JavaTimeModule());
  }

  @Test
  void testGetAllClusters() throws Exception {
    mockMvc.perform(get("/api/clusters"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == " + BASE_CLUSTER_ID + ")].name").value("Base Test Cluster"))
        .andExpect(jsonPath("$[?(@.id == " + ECO_CLUSTER_ID + ")].name").value("Eco Test Cluster"))
        .andExpect(jsonPath("$[?(@.id == " + ECO_CLUSTER_ID + ")].modeConfig.eco").value(true))
        .andExpect(jsonPath("$[?(@.id == " + ECO_CLUSTER_ID + ")].modeConfig.timeout").value(45))
        .andExpect(jsonPath("$[?(@.id == " + TIMED_CLUSTER_ID + ")].name").value("Timed Test Cluster"))
        .andExpect(jsonPath("$[?(@.id == " + TIMED_CLUSTER_ID + ")].modeConfig.assignedTimedPlaybacks[0].name")
            .value("Business Hours"));
  }

  @Test
  void testGetClusterById() throws Exception {
    mockMvc.perform(get("/api/clusters/{id}", BASE_CLUSTER_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(BASE_CLUSTER_ID))
        .andExpect(jsonPath("$.name").value("Base Test Cluster"))
        .andExpect(jsonPath("$.netId").value(NET_ID))
        .andExpect(jsonPath("$.defaultPlaylist.id").value(PLAYLIST_ID)); // Fixed: Access playlist through the nested
                                                                         // object
  }

  @Test
  void testGetClusterRaspberries() throws Exception {
    mockMvc.perform(get("/api/clusters/{id}/raspberries", BASE_CLUSTER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(BASE_RASPBERRY_ID))
            .andExpect(jsonPath("$[0].ipAddress").value("10.0.0.10")); // Changed from address to ipAddress
  }

  @Test
  void testDisableEcoMode() throws Exception {
    // First enable eco mode to ensure state is known
    mockMvc.perform(post("/api/clusters/{clusterId}/mode/eco", BASE_CLUSTER_ID)
                    .with(SecurityMockMvcRequestPostProcessors.csrf())
                    .param("timeout", "30"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.modeConfig.eco").value(true));

    // Then disable eco mode - using DELETE instead of POST
    mockMvc.perform(delete("/api/clusters/{clusterId}/mode/eco", BASE_CLUSTER_ID)
                    .with(SecurityMockMvcRequestPostProcessors.csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.modeConfig.eco").value(false));
  }

  @Test
  void testEnableNightMode() throws Exception {
    // Use query parameters instead of JSON body
    mockMvc.perform(post("/api/clusters/{clusterId}/mode/night", BASE_CLUSTER_ID)
                    .with(SecurityMockMvcRequestPostProcessors.csrf())
                    .param("startTime", "22:00")
                    .param("endTime", "06:00"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.modeConfig.nightMode").value(true))
            .andExpect(jsonPath("$.modeConfig.nightStartTime").value("22:00:00"))
            .andExpect(jsonPath("$.modeConfig.nightEndTime").value("06:00:00"));
  }

  @Test
  void testDisableNightMode() throws Exception {
    // First enable night mode to ensure state is known - using params instead of JSON body
    mockMvc.perform(post("/api/clusters/{clusterId}/mode/night", BASE_CLUSTER_ID)
                    .with(SecurityMockMvcRequestPostProcessors.csrf())
                    .param("startTime", "22:00")
                    .param("endTime", "06:00"))
            .andExpect(status().isOk());

    // Then disable night mode - checking the URL here
    mockMvc.perform(delete("/api/clusters/{clusterId}/mode/night", BASE_CLUSTER_ID)
                    .with(SecurityMockMvcRequestPostProcessors.csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.modeConfig.nightMode").value(false));
  }

  @Test
  @WithMockUser(username = "user1", authorities = { "NET_ADMIN" })
  void testAssignTimedPlayback() throws Exception {
    // First ensure the timed playback exists and is properly initialized
    mockMvc.perform(get("/api/timedPlaybacks/{id}", TIMED_PLAYBACK_ID))
            .andExpect(status().isOk());

    // Then try to assign it to the cluster
    mockMvc.perform(post("/api/clusters/{clusterId}/timedPlaybacks/{timedPlaybackId}",
                    BASE_CLUSTER_ID, TIMED_PLAYBACK_ID)
                    .with(SecurityMockMvcRequestPostProcessors.csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.modeConfig.assignedTimedPlaybacks[0].id").value(TIMED_PLAYBACK_ID));
  }

  @Test
  @WithMockUser(username = "user1", authorities = { "NET_ADMIN" })
  void testRemoveTimedPlayback() throws Exception {
    // First assign a timed playback to ensure it's there
    mockMvc.perform(post("/api/clusters/{clusterId}/timedPlaybacks/{timedPlaybackId}",
            BASE_CLUSTER_ID, TIMED_PLAYBACK_ID)
            .with(SecurityMockMvcRequestPostProcessors.csrf()));

    // Then remove it using DELETE with the proper path
    mockMvc.perform(delete("/api/clusters/{clusterId}/timedPlaybacks/{timedPlaybackId}",
                    BASE_CLUSTER_ID, TIMED_PLAYBACK_ID)
                    .with(SecurityMockMvcRequestPostProcessors.csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.modeConfig.assignedTimedPlaybacks").isEmpty());
  }

  @Test
  void testSetClusterPlaylist() throws Exception {
    // Create a DTO with updated playlist ID
    ClusterDTO updateDTO = new ClusterDTO(
            BASE_CLUSTER_ID,
            "Base Test Cluster",
            NET_ID,
            new PlaylistDTO(PLAYLIST_ID, "Test Playlist", null, true, State.PUBLIC, null),
            null,
            new HashSet<>(),
            new ModeConfigDTO(null, false, false, null, null, new ArrayList<>()),
            false);

    mockMvc.perform(put("/api/clusters/{id}", BASE_CLUSTER_ID)
                    .with(SecurityMockMvcRequestPostProcessors.csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(updateDTO)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.defaultPlaylist.id").value(PLAYLIST_ID));
  }

  @Test
  void testClusterNotFound() throws Exception {
    Long nonExistentClusterId = 9999L;
    mockMvc.perform(get("/api/clusters/{id}", nonExistentClusterId))
        .andExpect(status().isNotFound());
  }

  @Test
  void testInvalidClusterUpdate() throws Exception {
    // Create an invalid update DTO with null name
    ClusterDTO updateDTO = new ClusterDTO(
        BASE_CLUSTER_ID,
        null, // invalid: null name
        NET_ID,
        new PlaylistDTO(PLAYLIST_ID, "Test Playlist", null, true, State.PUBLIC, null),
        null,
        new HashSet<>(),
        new ModeConfigDTO(null, false, false, null, null, new ArrayList<>()),
        false);

    mockMvc.perform(put("/api/clusters/{id}", BASE_CLUSTER_ID)
        .with(SecurityMockMvcRequestPostProcessors.csrf())
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(updateDTO)))
        .andExpect(status().isBadRequest());
  }


  @Test
  void testDeleteCluster() throws Exception {
    mockMvc.perform(delete("/api/clusters/{id}", BASE_CLUSTER_ID)
        .with(SecurityMockMvcRequestPostProcessors.csrf()))
        .andExpect(status().isNoContent());

    mockMvc.perform(get("/api/clusters/{id}", BASE_CLUSTER_ID))
        .andExpect(status().isNotFound());
  }

  @Test
  void testMoveRaspberry() throws Exception {
    mockMvc.perform(post("/api/clusters/{sourceId}/move-raspberry/{raspberryId}/to/{targetId}",
                    BASE_CLUSTER_ID, BASE_RASPBERRY_ID, ECO_CLUSTER_ID)
                    .with(SecurityMockMvcRequestPostProcessors.csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(ECO_CLUSTER_ID))
            .andExpect(jsonPath("$.raspberryIds", org.hamcrest.Matchers.hasItem(BASE_RASPBERRY_ID.intValue())));
  }

  @Test
  void testMergeClusters() throws Exception {
    mockMvc.perform(post("/api/clusters/merge")
        .with(SecurityMockMvcRequestPostProcessors.csrf())
        .param("sourceClusterId", String.valueOf(ECO_CLUSTER_ID))
        .param("targetClusterId", String.valueOf(BASE_CLUSTER_ID))
        .param("useSourcePlaylist", "false"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(BASE_CLUSTER_ID));

    mockMvc.perform(get("/api/clusters/{id}", ECO_CLUSTER_ID))
        .andExpect(status().isNotFound());
  }

  @Test
  void testSplitCluster() throws Exception {
    ClusterCreateDTO newClusterDTO = new ClusterCreateDTO(
        "Split Cluster", NET_ID, PLAYLIST_ID);

    mockMvc.perform(post("/api/clusters/split")
        .with(SecurityMockMvcRequestPostProcessors.csrf())
        .param("sourceClusterId", String.valueOf(BASE_CLUSTER_ID))
        .param("useSourcePlaylist", "true")
        .param("raspberryIds", String.valueOf(BASE_RASPBERRY_ID))
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(newClusterDTO)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Split Cluster"));
  }

  @Test
  void testSplitClusterMissingParameters() throws Exception {
    ClusterCreateDTO newClusterDTO = new ClusterCreateDTO(
        "Split Cluster", NET_ID, PLAYLIST_ID);

    mockMvc.perform(post("/api/clusters/split")
        .with(SecurityMockMvcRequestPostProcessors.csrf())
        .param("sourceClusterId", String.valueOf(BASE_CLUSTER_ID))
        .param("useSourcePlaylist", "true")
        // Intentionally missing raspberryIds parameter
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(newClusterDTO)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void testEnableEcoMode() throws Exception {
    mockMvc.perform(post("/api/clusters/{clusterId}/mode/eco", BASE_CLUSTER_ID)
        .with(SecurityMockMvcRequestPostProcessors.csrf())
        .param("timeout", "30"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.modeConfig.eco").value(true))
        .andExpect(jsonPath("$.modeConfig.timeout").value(30));
  }
  
}