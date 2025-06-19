package at.qe.skeleton.tests.cluster;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.services.*;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.mappers.ClusterCreateMapper;
import at.qe.skeleton.mappers.ClusterMapper;
import at.qe.skeleton.model.*;
import at.qe.skeleton.mappers.ModeConfigMapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import org.h2.engine.Mode;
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
import java.time.LocalTime;
import java.util.*;
import java.sql.Timestamp;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
        private ModeConfigService modeConfigService;

        @MockBean
        private ModeConfigMapper modeConfigMapper;

        @MockBean
        private ClusterMapper clusterMapper;

        @MockBean
        private ClusterCreateMapper clusterCreateMapper;

        @MockBean
        private NetService netService;

        @MockBean
        private TimedPlaybackService timedPlaybackService;

        private ObjectMapper objectMapper;

        private Cluster baseCluster;
        private Cluster ecoCluster;
        private Cluster timedCluster;
        private ClusterDTO baseClusterDTO;
        private ClusterDTO ecoClusterDTO;
        private ClusterDTO timedClusterDTO;
        private ClusterCreateDTO baseClusterCreateDTO;
        private ClusterCreateDTO ecoClusterCreateDTO;
        private ClusterCreateDTO timedClusterCreateDTO;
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
                // Fix PlaylistDTO constructor
                PlaylistDTO playlistDTO = new PlaylistDTO(20L, "Test Playlist", "Test Description", true, State.PUBLIC,
                                Collections.emptyList());

                // Set up base ModeConfig
                ModeConfig baseConfig = new ModeConfig();
                baseConfig.setEco(false);
                baseConfig.setNightMode(false);
                baseConfig.setAssignedTimedPlaybacks(new ArrayList<>());
                baseCluster.setModeConfig(baseConfig);
                // Fix ModeConfigDTO constructor
                ModeConfigDTO baseConfigDTO = new ModeConfigDTO(
                                30, // timeout
                                false, // eco
                                false, // nightMode
                                null, // nightStartTime
                                null, // nightEndTime
                                new ArrayList<>() // assignedTimedPlaybacks
                );

                raspberryIds = Set.of(101L, 102L);

                // Use the actual constructor format for your CreateDTO
                baseClusterCreateDTO = new ClusterCreateDTO("Base Cluster", 10L, 20L);

                // Set up eco cluster (now a regular cluster with eco mode config)
                ecoCluster = new Cluster();
                ecoCluster.setId(2L);
                ecoCluster.setName("Eco Cluster");
                ecoCluster.setNet(net);
                ecoCluster.setDefaultPlaylist(playlist);

                ModeConfig ecoConfig = new ModeConfig();
                ecoConfig.setEco(true);
                ecoConfig.setEcoTimeout(30);
                ecoConfig.setNightMode(false);
                ecoConfig.setAssignedTimedPlaybacks(new ArrayList<>());
                ecoCluster.setModeConfig(ecoConfig);

                // Fix ModeConfigDTO constructor for eco mode
                ModeConfigDTO ecoConfigDTO = new ModeConfigDTO(
                                30, // timeout
                                true, // eco
                                false, // nightMode
                                null, // nightStartTime
                                null, // nightEndTime
                                new ArrayList<>() // assignedTimedPlaybacks
                );

                // For eco create DTO - set proper constructor
                ecoClusterCreateDTO = new ClusterCreateDTO("Eco Cluster", 10L, 20L);

                // Set up timed cluster (now a regular cluster with timed playback config)
                timedCluster = new Cluster();
                timedCluster.setId(3L);
                timedCluster.setName("Timed Cluster");
                timedCluster.setNet(net);
                timedCluster.setDefaultPlaylist(playlist);

                // Set up timed ModeConfig
                ModeConfig timedConfig = new ModeConfig();
                timedConfig.setEco(false);
                timedConfig.setNightMode(false);

                Playlist timedPlaylist = new Playlist();
                timedPlaylist.setId(30L);
                // Fix PlaylistDTO constructor
                PlaylistDTO timedPlaylistDTO = new PlaylistDTO(30L, "Timed Playlist", "Timed Description", true,
                                State.PUBLIC, Collections.emptyList());

                TimedPlayback timedPlayback = new TimedPlayback();
                timedPlayback.setStartTime(LocalTime.of(8, 0));
                timedPlayback.setEndTime(LocalTime.of(17, 0));
                timedPlayback.setPlaylist(timedPlaylist);

                List<TimedPlayback> timedPlaybacks = List.of(timedPlayback);
                timedConfig.setAssignedTimedPlaybacks(timedPlaybacks);
                timedCluster.setModeConfig(timedConfig);

                // Create appropriate ModeConfigDTO for timed cluster
                List<TimedPlaybackDTO> timedPlaybackDTOs = new ArrayList<>();
                // Fix TimedPlaybackDTO constructor
                timedPlaybackDTOs.add(new TimedPlaybackDTO(
                                1L, // id
                                1L,
                                "Test Timed Playback",
                                LocalTime.of(8, 0),
                                LocalTime.of(17, 0),
                                30L // playlistId
                ));

                // Fix ModeConfigDTO constructor for timed mode
                ModeConfigDTO timedConfigDTO = new ModeConfigDTO(
                                null, // timeout
                                false, // eco
                                false, // nightMode
                                null, // nightStartTime
                                null, // nightEndTime
                                timedPlaybackDTOs // assignedTimedPlaybacks
                );

                timedClusterCreateDTO = new ClusterCreateDTO("Timed Cluster", 10L, 20L);

                // Initialize the DTOs with proper values
                baseClusterDTO = new ClusterDTO(
                                1L, "Base Cluster", 10L, playlistDTO, null, raspberryIds,
                                baseConfigDTO, false, null, null, null);

                ecoClusterDTO = new ClusterDTO(
                                2L, "Eco Cluster", 10L, playlistDTO, null, raspberryIds,
                                ecoConfigDTO, false, null, null, null);

                timedClusterDTO = new ClusterDTO(
                                3L, "Timed Cluster", 10L, playlistDTO, null, raspberryIds,
                                timedConfigDTO, false, null, null, null);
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
                                .andExpect(jsonPath("$[1].modeConfig.timeout").value(30)) // Updated path
                                .andExpect(jsonPath("$[2].id").value(3))
                                .andExpect(jsonPath("$[2].modeConfig.assignedTimedPlaybacks[0].startTime")
                                                .value(Matchers.containsString("08:00"))); // Updated path
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testGetClustersByNet() throws Exception {
                Long netId = 10L;
                List<Cluster> clusters = Arrays.asList(baseCluster, ecoCluster);
                List<ClusterDTO> clusterDTOs = Arrays.asList(baseClusterDTO, ecoClusterDTO);

                Mockito.when(netService.getClustersByNet(netId)).thenReturn(clusters);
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
                Mockito.when(netService.getClustersByNet(netId))
                                .thenThrow(new EntityNotFoundException("Net not found"));

                mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters/by-net/{netId}", netId)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound());
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testGetClusterById() throws Exception {
                Long clusterId = 1L;
                Mockito.when(clusterService.getCluster(clusterId)).thenReturn(baseCluster);
                Mockito.when(clusterMapper.mapTo(baseCluster)).thenReturn(baseClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters/{id}", clusterId)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.name").value("Base Cluster"))
                                .andExpect(jsonPath("$.netId").value(10))
                                .andExpect(jsonPath("$.defaultPlaylist.id").value(20))
                                .andExpect(jsonPath("$.raspberryIds").isArray())
                                .andExpect(jsonPath("$.raspberryIds", Matchers.hasSize(2)));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testGetClusterByIdNotFound() throws Exception {
                Long clusterId = 999L;
                Mockito.when(clusterService.getCluster(clusterId))
                                .thenThrow(new EntityNotFoundException("Cluster not found"));

                mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters/{id}", clusterId)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound());
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testCreateBaseCluster() throws Exception {
                Mockito.when(clusterCreateMapper.mapFrom(any(ClusterCreateDTO.class))).thenReturn(baseCluster);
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
                Mockito.when(clusterCreateMapper.mapFrom(any(ClusterCreateDTO.class))).thenReturn(ecoCluster);
                Mockito.when(clusterService.saveCluster(ecoCluster)).thenReturn(ecoCluster);
                Mockito.when(clusterMapper.mapTo(ecoCluster)).thenReturn(ecoClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(ecoClusterCreateDTO)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(2))
                                .andExpect(jsonPath("$.name").value("Eco Cluster"))
                                .andExpect(jsonPath("$.modeConfig.timeout").value(30)); // Updated path
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testCreateTimedCluster() throws Exception {
                Mockito.when(clusterCreateMapper.mapFrom(any(ClusterCreateDTO.class))).thenReturn(timedCluster);
                Mockito.when(clusterService.saveCluster(timedCluster)).thenReturn(timedCluster);
                Mockito.when(clusterMapper.mapTo(timedCluster)).thenReturn(timedClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(timedClusterCreateDTO)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(3))
                                .andExpect(jsonPath("$.name").value("Timed Cluster"))
                                .andExpect(jsonPath("$.modeConfig.assignedTimedPlaybacks[0].startTime")
                                                .value(Matchers.containsString("08:00")))
                                .andExpect(jsonPath("$.modeConfig.assignedTimedPlaybacks[0].endTime")
                                                .value(Matchers.containsString("17:00")));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testCreateClusterWithInvalidInput() throws Exception {
                Mockito.when(clusterCreateMapper.mapFrom(any(ClusterCreateDTO.class))).thenReturn(baseCluster);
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
                Mockito.when(clusterMapper.mapFrom(any(ClusterDTO.class))).thenReturn(baseCluster);
                Mockito.when(clusterService.updateCluster(eq(1L), any(Cluster.class))).thenReturn(baseCluster);
                Mockito.when(clusterMapper.mapTo(baseCluster)).thenReturn(baseClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.put("/api/clusters/{id}", 1L)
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

                mockMvc.perform(MockMvcRequestBuilders.put("/api/clusters/{id}", 1L)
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

                mockMvc.perform(MockMvcRequestBuilders.put("/api/clusters/{id}", 1L)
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

                // Use the proper constructor for your ClusterCreateDTO
                ClusterCreateDTO createDTO = new ClusterCreateDTO(newClusterName, 10L, 20L);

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

                // Create DTO for request body with playlist ID - use proper constructor
                ClusterCreateDTO createDTO = new ClusterCreateDTO(newClusterName, 10L, playlistId);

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

        // TODO enable once error handling was done

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testSplitClusterMissingParameters() throws Exception {
                // Create a DTO with just the cluster name
                ClusterCreateDTO createDTO = new ClusterCreateDTO("Split Cluster", 10L, null);

                // Mock the exception that would be thrown when raspberryIds is missing
                Mockito.when(clusterService.splitCluster(
                                eq(1L), eq("Split Cluster"), eq(null), eq(true), eq(null)))
                                .thenThrow(new InvalidEntityException("Required parameter raspberryIds is missing"));

                // Send the request with sourceClusterId and useSourcePlaylist parameters
                // but intentionally omit the raspberryIds parameter to test validation
                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters/split")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .param("sourceClusterId", "1")
                                .param("useSourcePlaylist", "true")
                                // No raspberryIds parameter
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createDTO)))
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

                // Create DTO for request body without playlistId
                ClusterCreateDTO createDTO = new ClusterCreateDTO(newClusterName, 10L, null);

                Mockito.when(clusterService.splitCluster(
                                eq(sourceClusterId), eq(newClusterName), eq(raspberryIds), eq(useSourcePlaylist),
                                eq(null)))
                                .thenThrow(new InvalidEntityException(
                                                "Playlist ID must be provided when not using source playlist"));

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters/split")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .param("sourceClusterId", sourceClusterId.toString())
                                .param("useSourcePlaylist", String.valueOf(useSourcePlaylist))
                                .param("raspberryIds", "101") // Convert Set to individual params
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createDTO)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testUpdateClusterModeConfig() throws Exception {
                Long clusterId = 1L;
                Long modeConfigId = 42L; // Make sure to use a specific ID

                // Create a new ModeConfig with updated settings
                ModeConfigDTO updatedModeConfigDTO = new ModeConfigDTO(
                                45, // timeout
                                true, // eco mode
                                true, // night mode
                                LocalTime.of(22, 0), // night start time
                                LocalTime.of(6, 0), // night end time
                                new ArrayList<>() // assignedTimedPlaybacks
                );

                ModeConfig updatedModeConfig = new ModeConfig();
                updatedModeConfig.setId(modeConfigId); // Set the specific ID
                updatedModeConfig.setEco(true);
                updatedModeConfig.setEcoTimeout(45);
                updatedModeConfig.setNightMode(true);
                updatedModeConfig.setNightStartTime(LocalTime.of(22, 0));
                updatedModeConfig.setNightEndTime(LocalTime.of(6, 0));
                updatedModeConfig.setAssignedTimedPlaybacks(new ArrayList<>());

                Mockito.when(modeConfigMapper.mapFrom(any(ModeConfigDTO.class))).thenReturn(updatedModeConfig);
                Mockito.when(modeConfigService.getModeConfig(eq(modeConfigId))).thenReturn(updatedModeConfig);
                Mockito.when(clusterService.updateModeConfig(eq(clusterId), eq(updatedModeConfig)))
                                .thenReturn(baseCluster);
                Mockito.when(clusterMapper.mapTo(baseCluster)).thenReturn(baseClusterDTO);

                // Instead of letting the mock MVC serialize the LocalTime values, create the
                // request body manually
                String requestBody = "{"
                                + "\"timeout\": 45,"
                                + "\"eco\": true,"
                                + "\"nightMode\": true,"
                                + "\"nightStartTime\": \"22:00:00\","
                                + "\"nightEndTime\": \"06:00:00\","
                                + "\"assignedTimedPlaybacks\": []"
                                + "}";

                mockMvc.perform(MockMvcRequestBuilders.put("/api/clusters/{clusterId}/mode-config", clusterId)
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.name").value("Base Cluster"));

                Mockito.verify(modeConfigMapper).mapFrom(any(ModeConfigDTO.class));
                Mockito.verify(clusterService).updateModeConfig(eq(clusterId), eq(updatedModeConfig));
                Mockito.verify(clusterMapper).mapTo(baseCluster);
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testEnableEcoMode() throws Exception {
                Long clusterId = 1L;
                Integer timeout = 60;

                // Create a new ModeConfig with eco mode enabled
                ModeConfig ecoEnabledConfig = new ModeConfig();
                ecoEnabledConfig.setEco(true);
                ecoEnabledConfig.setEcoTimeout(60);
                ecoEnabledConfig.setNightMode(false);
                ecoEnabledConfig.setAssignedTimedPlaybacks(new ArrayList<>());

                Mockito.when(clusterService.getCluster(clusterId)).thenReturn(baseCluster);
                Mockito.when(clusterService.updateModeConfig(eq(clusterId), any(ModeConfig.class)))
                                .thenReturn(ecoCluster);
                Mockito.when(clusterMapper.mapTo(ecoCluster)).thenReturn(ecoClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters/{clusterId}/mode/eco", clusterId)
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .param("timeout", timeout.toString())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(2))
                                .andExpect(jsonPath("$.name").value("Eco Cluster"))
                                .andExpect(jsonPath("$.modeConfig.eco").value(true))
                                .andExpect(jsonPath("$.modeConfig.timeout").value(30));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testDisableEcoMode() throws Exception {
                Long clusterId = 2L;

                // Create a new ModeConfig with eco mode disabled
                ModeConfig ecoDisabledConfig = new ModeConfig();
                ecoDisabledConfig.setEco(false);
                ecoDisabledConfig.setEcoTimeout(30); // Keep the existing timeout
                ecoDisabledConfig.setNightMode(false);
                ecoDisabledConfig.setAssignedTimedPlaybacks(new ArrayList<>());

                Mockito.when(clusterService.getCluster(clusterId)).thenReturn(ecoCluster);
                Mockito.when(clusterService.updateModeConfig(eq(clusterId), any(ModeConfig.class)))
                                .thenReturn(baseCluster);
                Mockito.when(clusterMapper.mapTo(baseCluster)).thenReturn(baseClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.delete("/api/clusters/{clusterId}/mode/eco", clusterId)
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.name").value("Base Cluster"))
                                .andExpect(jsonPath("$.modeConfig.eco").value(false));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testEnableNightMode() throws Exception {
                Long clusterId = 1L;
                String startTime = "22:00";
                String endTime = "06:00";

                // Create a night mode cluster for testing
                Cluster nightModeCluster = new Cluster();
                nightModeCluster.setId(4L);
                nightModeCluster.setName("Night Mode Cluster");
                nightModeCluster.setNet(baseCluster.getNet());
                nightModeCluster.setDefaultPlaylist(baseCluster.getDefaultPlaylist());

                ModeConfig nightModeConfig = new ModeConfig();
                nightModeConfig.setEco(false);
                nightModeConfig.setNightMode(true);
                nightModeConfig.setNightStartTime(LocalTime.of(22, 0));
                nightModeConfig.setNightEndTime(LocalTime.of(6, 0));
                nightModeConfig.setAssignedTimedPlaybacks(new ArrayList<>());
                nightModeCluster.setModeConfig(nightModeConfig);

                // Create DTO for the night mode cluster
                ModeConfigDTO nightModeConfigDTO = new ModeConfigDTO(
                                null, // timeout
                                false, // eco
                                true, // nightMode
                                LocalTime.of(22, 0), // nightStartTime
                                LocalTime.of(6, 0), // nightEndTime
                                new ArrayList<>() // assignedTimedPlaybacks
                );

                ClusterDTO nightModeClusterDTO = new ClusterDTO(4L, "Night Mode Cluster",
                                baseClusterDTO.netId(), baseClusterDTO.defaultPlaylist(), null, raspberryIds,
                                nightModeConfigDTO, false, null, null, null);

                Mockito.when(clusterService.getCluster(clusterId)).thenReturn(baseCluster);
                Mockito.when(clusterService.updateModeConfig(eq(clusterId), any(ModeConfig.class)))
                                .thenReturn(nightModeCluster);
                Mockito.when(clusterMapper.mapTo(nightModeCluster)).thenReturn(nightModeClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters/{clusterId}/mode/night", clusterId)
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .param("startTime", startTime)
                                .param("endTime", endTime)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(4))
                                .andExpect(jsonPath("$.name").value("Night Mode Cluster"))
                                .andExpect(jsonPath("$.modeConfig.nightMode").value(true))
                                .andExpect(jsonPath("$.modeConfig.nightStartTime").value("22:00:00"))
                                .andExpect(jsonPath("$.modeConfig.nightEndTime").value("06:00:00"));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testDisableNightMode() throws Exception {
                // Create a night mode cluster for testing
                Cluster nightModeCluster = new Cluster();
                nightModeCluster.setId(4L);
                nightModeCluster.setName("Night Mode Cluster");
                nightModeCluster.setNet(baseCluster.getNet());
                nightModeCluster.setDefaultPlaylist(baseCluster.getDefaultPlaylist());

                ModeConfig nightModeConfig = new ModeConfig();
                nightModeConfig.setEco(false);
                nightModeConfig.setNightMode(true);
                nightModeConfig.setNightStartTime(LocalTime.of(22, 0));
                nightModeConfig.setNightEndTime(LocalTime.of(6, 0));
                nightModeConfig.setAssignedTimedPlaybacks(new ArrayList<>());
                nightModeCluster.setModeConfig(nightModeConfig);

                Long clusterId = 4L;

                Mockito.when(clusterService.getCluster(clusterId)).thenReturn(nightModeCluster);
                Mockito.when(clusterService.updateModeConfig(eq(clusterId), any(ModeConfig.class)))
                                .thenReturn(baseCluster);
                Mockito.when(clusterMapper.mapTo(baseCluster)).thenReturn(baseClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders.delete("/api/clusters/{clusterId}/mode/night", clusterId)
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.name").value("Base Cluster"))
                                .andExpect(jsonPath("$.modeConfig.nightMode").value(false));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN", "NET_ADMIN" })
        void testUnassignTimedPlaybackFromCluster() throws Exception {
                Long clusterId = 1L;
                Long timedPlaybackId = 1L;

                // Create a TimedPlayback object to use in the verification
                TimedPlayback timedPlayback = new TimedPlayback();
                timedPlayback.setId(timedPlaybackId);

                Mockito.when(clusterService.getCluster(clusterId)).thenReturn(baseCluster);
                // Add this mock to return the TimedPlayback object
                Mockito.when(timedPlaybackService.getTimedPlayback(timedPlaybackId)).thenReturn(timedPlayback);
                // Change the mock to match the actual service method signature
                Mockito.doNothing().when(modeConfigService).unassignTimedPlayback(anyLong(), any(TimedPlayback.class));
                Mockito.when(clusterMapper.mapTo(baseCluster)).thenReturn(baseClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders
                                .delete("/api/clusters/{clusterId}/timedPlaybacks/{timedPlaybackId}",
                                                clusterId, timedPlaybackId)
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.name").value("Base Cluster"));

                // Use the TimedPlayback object in the verification
                Mockito.verify(modeConfigService).unassignTimedPlayback(baseCluster.getModeConfig().getId(),
                                timedPlayback);
        }

        // Also fix the testAssignTimedPlaybackToCluster method the same way
        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN", "NET_ADMIN" })
        void testAssignTimedPlaybackToCluster() throws Exception {
                Long clusterId = 1L;
                Long timedPlaybackId = 1L;

                // Create a TimedPlayback object to use in the verification
                TimedPlayback timedPlayback = new TimedPlayback();
                timedPlayback.setId(timedPlaybackId);

                Mockito.when(clusterService.getCluster(clusterId)).thenReturn(baseCluster);
                // Add this mock to return the TimedPlayback object
                Mockito.when(timedPlaybackService.getTimedPlayback(timedPlaybackId)).thenReturn(timedPlayback);
                // Change the mock to match the actual service method signature
                Mockito.doNothing().when(modeConfigService).assignTimedPlayback(anyLong(), any(TimedPlayback.class));
                Mockito.when(clusterMapper.mapTo(baseCluster)).thenReturn(baseClusterDTO);

                mockMvc.perform(MockMvcRequestBuilders
                                .post("/api/clusters/{clusterId}/timedPlaybacks/{timedPlaybackId}",
                                                clusterId, timedPlaybackId)
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.name").value("Base Cluster"));

                // Use the TimedPlayback object in the verification
                Mockito.verify(modeConfigService).assignTimedPlayback(baseCluster.getModeConfig().getId(),
                                timedPlayback);
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testEnableEcoModeClusterNotFound() throws Exception {
                Long clusterId = 999L;
                Integer timeout = 60;

                Mockito.when(clusterService.getCluster(clusterId))
                                .thenThrow(new EntityNotFoundException("Cluster not found"));

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters/{clusterId}/mode/eco", clusterId)
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .param("timeout", timeout.toString())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound());
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testEnableNightModeInvalidTimeFormat() throws Exception {
                Long clusterId = 1L;
                String invalidStartTime = "invalid-time"; // Invalid time format
                String endTime = "06:00";

                Mockito.when(clusterService.getCluster(clusterId)).thenReturn(baseCluster);

                // The controller will try to parse the time and throw an exception
                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters/{clusterId}/mode/night", clusterId)
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .param("startTime", invalidStartTime)
                                .param("endTime", endTime)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isBadRequest());
        }
}
