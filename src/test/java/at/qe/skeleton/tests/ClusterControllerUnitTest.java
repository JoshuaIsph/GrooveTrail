package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.services.*;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.mappers.ClusterCreateMapper;
import at.qe.skeleton.mappers.ClusterMapper;
import at.qe.skeleton.model.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.hamcrest.Matchers;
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

import java.time.*;
import java.util.*;
import java.sql.Timestamp;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/*
@SpringBootTest
@AutoConfigureMockMvc
public class ClusterControllerUnitTest {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private UserxService userxService;

        @MockBean
        private ClusterService clusterService;

        @MockBean
        private ClusterMapper clusterMapper;

        @MockBean
        private ClusterCreateMapper clusterCreateMapper;

        private ObjectMapper objectMapper;

        private Cluster baseCluster;
        private EcoCluster ecoCluster;
        private TimedPlaybackCluster timedCluster;
        private ClusterBaseDTO baseClusterDTO;
        private ClusterEcoDTO ecoClusterDTO;
        private ClusterTimedDTO timedClusterDTO;
        private ClusterBaseCreateDTO baseClusterCreateDTO;
        private ClusterEcoCreateDTO ecoClusterCreateDTO;
        private ClusterTimedCreateDTO timedClusterCreateDTO;
        private Set<Long> raspberryIds;

        @BeforeEach
        public void setUp() {
                objectMapper = new ObjectMapper();
                objectMapper.registerModule(new JavaTimeModule());

                // Set up test data
                baseCluster = new Cluster();
                baseCluster.setId(1L);
                baseCluster.setName("Base Cluster");

                Net net = new Net();
                net.setId(10L);
                baseCluster.setNet(net);

                Playlist playlist = new Playlist();
                playlist.setId(20L);
                baseCluster.setDefaultPlaylist(playlist);

                raspberryIds = Set.of(101L, 102L);

                baseClusterDTO = new ClusterBaseDTO(1L, "Base Cluster", 10L, 20L, raspberryIds);

                baseClusterCreateDTO = new ClusterBaseCreateDTO(
                                "Base Cluster", 10L, 20L);

                // Set up eco cluster
                ecoCluster = new EcoCluster();
                ecoCluster.setId(2L);
                ecoCluster.setName("Eco Cluster");
                ecoCluster.setNet(net);
                ecoCluster.setDefaultPlaylist(playlist);
                ecoCluster.setTimeoutDuration(30);

                ecoClusterDTO = new ClusterEcoDTO(2L, "Eco Cluster", 10L, 20L, raspberryIds, 30);

                ecoClusterCreateDTO = new ClusterEcoCreateDTO("Eco Cluster", 10L, 20L, 30);

                // Set up timed cluster
                timedCluster = new TimedPlaybackCluster();
                timedCluster.setId(3L);
                timedCluster.setName("Timed Cluster");
                timedCluster.setNet(net);
                timedCluster.setDefaultPlaylist(playlist);

                Playlist timedPlaylist = new Playlist();
                timedPlaylist.setId(30L);
                timedCluster.setTimedPlaylist(timedPlaylist);

                timedCluster.setStartTime(Timestamp.valueOf(LocalDateTime.of(2025, 5, 7, 8, 0)));
                timedCluster.setEndTime(Timestamp.valueOf(LocalDateTime.of(2025, 5, 7, 17, 0)));

                timedClusterDTO = new ClusterTimedDTO(
                                3L, "Timed Cluster", 10L, 20L, raspberryIds,
                                Timestamp.valueOf(LocalDateTime.of(2025, 5, 7, 8, 0)),
                                Timestamp.valueOf(LocalDateTime.of(2025, 5, 7, 17, 0)),
                                30L);

                timedClusterCreateDTO = new ClusterTimedCreateDTO(
                                "Timed Cluster", 10L, 20L,
                                Timestamp.valueOf(LocalDateTime.of(2025, 5, 7, 8, 0)),
                                Timestamp.valueOf(LocalDateTime.of(2025, 5, 7, 17, 0)),
                                30L);
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testGetAllClusters() throws Exception {
                List<Cluster> clusters = Arrays.asList(baseCluster, ecoCluster, timedCluster);
                List<ClusterDTO> clusterDTOs = Arrays.asList(baseClusterDTO, ecoClusterDTO, timedClusterDTO);

                Mockito.when(clusterService.getAllClusters()).thenReturn(clusters);
                Mockito.when(clusterMapper.mapTo(baseCluster)).thenReturn(baseClusterDTO);
                Mockito.when(clusterMapper.mapTo(ecoCluster)).thenReturn(ecoClusterDTO);
                Mockito.when(clusterMapper.mapTo(timedCluster)).thenReturn(timedClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", Matchers.hasSize(3)))
                                .andExpect(jsonPath("$[0].id").value(1))
                                .andExpect(jsonPath("$[0].name").value("Base Cluster"))
                                .andExpect(jsonPath("$[1].id").value(2))
                                .andExpect(jsonPath("$[1].timeoutDuration").value(30))
                                .andExpect(jsonPath("$[2].id").value(3))
                                .andExpect(jsonPath("$[2].startTime").value(Matchers.containsString("00:00")));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testGetClustersByNet() throws Exception {
                Long netId = 10L;
                List<Cluster> clusters = Arrays.asList(baseCluster, ecoCluster);
                List<ClusterDTO> clusterDTOs = Arrays.asList(baseClusterDTO, ecoClusterDTO);

                Mockito.when(clusterService.getClustersByNet(netId)).thenReturn(clusters);
                Mockito.when(clusterMapper.mapTo(baseCluster)).thenReturn(baseClusterDTO);
                Mockito.when(clusterMapper.mapTo(ecoCluster)).thenReturn(ecoClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters/by-net/{netId}", netId)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", Matchers.hasSize(2)))
                                .andExpect(jsonPath("$[0].netId").value(10))
                                .andExpect(jsonPath("$[1].netId").value(10));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testGetClustersByNetNotFound() throws Exception {
                Long netId = 999L;
                Mockito.when(clusterService.getClustersByNet(netId))
                                .thenThrow(new EntityNotFoundException("Net not found"));

                mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters/by-net/{netId}", netId)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound());

        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testGetClusterById() throws Exception {
                Long clusterId = 1L;
                Mockito.when(clusterService.getCluster(clusterId)).thenReturn(Optional.of(baseCluster));
                Mockito.when(clusterMapper.mapTo(baseCluster)).thenReturn(baseClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters/{id}", clusterId)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.name").value("Base Cluster"))
                                .andExpect(jsonPath("$.netId").value(10))
                                .andExpect(jsonPath("$.playlistId").value(20))
                                .andExpect(jsonPath("$.rasperryIds").isArray())
                                .andExpect(jsonPath("$.rasperryIds", Matchers.hasSize(2)));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testGetClusterByIdNotFound() throws Exception {
                Long clusterId = 999L;
                Mockito.when(clusterService.getCluster(clusterId)).thenReturn(Optional.empty());

                mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters/{id}", clusterId)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound());
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testCreateBaseCluster() throws Exception {
                Mockito.when(clusterCreateMapper.mapFrom(any(ClusterBaseCreateDTO.class))).thenReturn(baseCluster);
                Mockito.when(clusterService.saveCluster(baseCluster)).thenReturn(baseCluster);
                Mockito.when(clusterMapper.mapTo(baseCluster)).thenReturn(baseClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(baseClusterCreateDTO)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.name").value("Base Cluster"));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testCreateEcoCluster() throws Exception {
                Mockito.when(clusterCreateMapper.mapFrom(any(ClusterEcoCreateDTO.class))).thenReturn(ecoCluster);
                Mockito.when(clusterService.saveCluster(ecoCluster)).thenReturn(ecoCluster);
                Mockito.when(clusterMapper.mapTo(ecoCluster)).thenReturn(ecoClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(ecoClusterCreateDTO)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(2))
                                .andExpect(jsonPath("$.name").value("Eco Cluster"))
                                .andExpect(jsonPath("$.timeoutDuration").value(30));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testCreateTimedCluster() throws Exception {
                Mockito.when(clusterCreateMapper.mapFrom(any(ClusterTimedCreateDTO.class))).thenReturn(timedCluster);
                Mockito.when(clusterService.saveCluster(timedCluster)).thenReturn(timedCluster);
                Mockito.when(clusterMapper.mapTo(timedCluster)).thenReturn(timedClusterDTO);

                LocalDateTime expectedStart = LocalDateTime.of(2025, 5, 7, 8, 0);
                String expectedSerializedStart = expectedStart
                                .atZone(ZoneId.systemDefault())
                                .withZoneSameInstant(ZoneOffset.UTC)
                                .toLocalDateTime()
                                .toString();
                LocalDateTime expectedEnd = LocalDateTime.of(2025, 5, 7, 17, 0);
                String expectedSerializedEnd = expectedEnd
                                .atZone(ZoneId.systemDefault())
                                .withZoneSameInstant(ZoneOffset.UTC)
                                .toLocalDateTime()
                                .toString();

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(timedClusterCreateDTO)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(3))
                                .andExpect(jsonPath("$.name").value("Timed Cluster"))
                                .andExpect(jsonPath("$.startTime")
                                                .value(Matchers.containsString(expectedSerializedStart)))
                                .andExpect(jsonPath("$.endTime").value(Matchers.containsString(expectedSerializedEnd)));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testCreateClusterWithInvalidInput() throws Exception {
                Mockito.when(clusterCreateMapper.mapFrom(any(ClusterBaseCreateDTO.class))).thenReturn(baseCluster);
                Mockito.when(clusterService.saveCluster(baseCluster))
                                .thenThrow(new InvalidEntityException("Invalid cluster data"));

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(baseClusterCreateDTO)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testUpdateCluster() throws Exception {
                Mockito.when(clusterMapper.mapFrom(any(ClusterBaseDTO.class))).thenReturn(baseCluster);
                Mockito.when(clusterService.updateCluster(eq(1L), any(Cluster.class))).thenReturn(baseCluster);
                Mockito.when(clusterMapper.mapTo(baseCluster)).thenReturn(baseClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.put("/api/clusters")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(baseClusterDTO)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.name").value("Base Cluster"));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testUpdateClusterNotFound() throws Exception {
                Mockito.when(clusterMapper.mapFrom(any(ClusterDTO.class))).thenReturn(baseCluster);
                Mockito.when(clusterService.updateCluster(eq(1L), any(Cluster.class)))
                                .thenThrow(new EntityNotFoundException("Cluster not found"));

                mockMvc.perform(MockMvcRequestBuilders.put("/api/clusters")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(baseClusterDTO)))
                                .andExpect(status().isNotFound());
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testUpdateClusterWithInvalidData() throws Exception {
                Mockito.when(clusterMapper.mapFrom(any(ClusterDTO.class))).thenReturn(baseCluster);
                Mockito.when(clusterService.updateCluster(eq(1L), any(Cluster.class)))
                                .thenThrow(new InvalidEntityException("Invalid cluster data"));

                mockMvc.perform(MockMvcRequestBuilders.put("/api/clusters")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(baseClusterDTO)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testDeleteCluster() throws Exception {
                Long clusterId = 1L;

                mockMvc.perform(MockMvcRequestBuilders.delete("/api/clusters/{id}", clusterId)
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNoContent());

                Mockito.verify(clusterService, Mockito.times(1)).deleteCluster(clusterId);
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testDeleteClusterNotFound() throws Exception {
                Long clusterId = 999L;

                Mockito.doThrow(new EntityNotFoundException("Cluster not found"))
                                .when(clusterService).deleteCluster(clusterId);

                mockMvc.perform(MockMvcRequestBuilders.delete("/api/clusters/{id}", clusterId)
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound());
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testMoveRaspberry() throws Exception {
                Long sourceClusterId = 1L;
                Long targetClusterId = 2L;
                Long raspberryId = 101L;

                Mockito.when(clusterService.moveRaspberry(sourceClusterId, targetClusterId, raspberryId))
                                .thenReturn(ecoCluster);
                Mockito.when(clusterMapper.mapTo(ecoCluster)).thenReturn(ecoClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders
                                .post("/api/clusters/{sourceId}/move-raspberry/{raspberryId}/to/{targetId}",
                                                sourceClusterId, raspberryId, targetClusterId)
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(2))
                                .andExpect(jsonPath("$.name").value("Eco Cluster"));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testMoveRaspberryNotFound() throws Exception {
                Long sourceClusterId = 1L;
                Long targetClusterId = 2L;
                Long raspberryId = 999L;

                Mockito.when(clusterService.moveRaspberry(sourceClusterId, targetClusterId, raspberryId))
                                .thenThrow(new EntityNotFoundException("Raspberry not found"));

                mockMvc.perform(MockMvcRequestBuilders
                                .post("/api/clusters/{sourceId}/move-raspberry/{raspberryId}/to/{targetId}",
                                                sourceClusterId, raspberryId, targetClusterId)
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound());
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testMergeClusters() throws Exception {
                Long sourceClusterId = 2L;
                Long targetClusterId = 1L;
                Boolean useSourcePlaylist = true;

                Mockito.when(clusterService.mergeClusters(sourceClusterId, targetClusterId, useSourcePlaylist))
                                .thenReturn(baseCluster);
                Mockito.when(clusterMapper.mapTo(baseCluster)).thenReturn(baseClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters/merge")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .param("sourceClusterId", sourceClusterId.toString())
                                .param("targetClusterId", targetClusterId.toString())
                                .param("useSourcePlaylist", useSourcePlaylist.toString())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.name").value("Base Cluster"));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testMergeClustersInvalidOperation() throws Exception {
                Long sourceClusterId = 2L;
                Long targetClusterId = 1L;
                Boolean useSourcePlaylist = true;

                Mockito.when(clusterService.mergeClusters(sourceClusterId, targetClusterId, useSourcePlaylist))
                                .thenThrow(new InvalidEntityException("Clusters must be in the same net"));

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters/merge")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .param("sourceClusterId", sourceClusterId.toString())
                                .param("targetClusterId", targetClusterId.toString())
                                .param("useSourcePlaylist", useSourcePlaylist.toString())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testSplitCluster() throws Exception {
                Long sourceClusterId = 1L;
                String newClusterName = "Split Cluster";
                Set<Long> raspberryIds = Set.of(101L);
                boolean useSourcePlaylist = true;

                ClusterBaseCreateDTO createDTO = new ClusterBaseCreateDTO(newClusterName, 10L, 20L);

                Mockito.when(clusterService.splitCluster(
                                eq(sourceClusterId), eq(newClusterName), eq(raspberryIds), eq(useSourcePlaylist),
                                eq(null)))
                                .thenReturn(ecoCluster);
                Mockito.when(clusterMapper.mapTo(ecoCluster)).thenReturn(ecoClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters/split")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .param("sourceClusterId", sourceClusterId.toString())
                                .param("useSourcePlaylist", String.valueOf(useSourcePlaylist))
                                .param("raspberryIds", "101") // Convert Set to individual params
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createDTO)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(2))
                                .andExpect(jsonPath("$.name").value("Eco Cluster"));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testSplitClusterWithSpecificPlaylist() throws Exception {
                Long sourceClusterId = 1L;
                String newClusterName = "Split Cluster";
                Set<Long> raspberryIds = Set.of(101L);
                boolean useSourcePlaylist = false;
                Long playlistId = 30L;

                // Create DTO for request body with playlist ID
                ClusterBaseCreateDTO createDTO = new ClusterBaseCreateDTO(newClusterName, 10L, playlistId);

                Mockito.when(clusterService.splitCluster(
                                eq(sourceClusterId), eq(newClusterName), eq(raspberryIds), eq(useSourcePlaylist),
                                eq(playlistId)))
                                .thenReturn(timedCluster);
                Mockito.when(clusterMapper.mapTo(timedCluster)).thenReturn(timedClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters/split")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .param("sourceClusterId", sourceClusterId.toString())
                                .param("useSourcePlaylist", String.valueOf(useSourcePlaylist))
                                .param("raspberryIds", "101") // Convert Set to individual params
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createDTO)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(3))
                                .andExpect(jsonPath("$.name").value("Timed Cluster"));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testSplitClusterMissingParameters() throws Exception {
                // Missing raspberryIds
                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("sourceClusterId", 1L);
                requestBody.put("newClusterName", "Split Cluster");
                requestBody.put("useSourcePlaylist", true);

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters/split")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestBody)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testSplitClusterInvalidOperation() throws Exception {
                Long sourceClusterId = 1L;
                String newClusterName = "Split Cluster";
                Set<Long> raspberryIds = Set.of(101L);
                boolean useSourcePlaylist = false;
                // Missing playlistId when useSourcePlaylist is false

                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("sourceClusterId", sourceClusterId);
                requestBody.put("newClusterName", newClusterName);
                requestBody.put("raspberryIds", raspberryIds);
                requestBody.put("useSourcePlaylist", useSourcePlaylist);

                Mockito.when(clusterService.splitCluster(
                                eq(sourceClusterId), eq(newClusterName), eq(raspberryIds), eq(useSourcePlaylist),
                                eq(null)))
                                .thenThrow(new InvalidEntityException(
                                                "Playlist ID must be provided when not using source playlist"));

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters/split")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestBody)))
                                .andExpect(status().isBadRequest());
        }

}

 */