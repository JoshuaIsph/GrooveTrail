package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.ClusterRepository;
import at.qe.skeleton.services.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
/*
 * @SpringBootTest
 * 
 * @AutoConfigureMockMvc
 * 
 * @DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
 * public class ClusterControllerIntegrationTest {
 * 
 * @Autowired
 * private MockMvc mockMvc;
 * 
 * @Autowired
 * private ClusterService clusterService;
 * 
 * @Autowired
 * private NetService netService;
 * 
 * @Autowired
 * private PlaylistService playlistService;
 * 
 * @Autowired
 * private RaspberryService raspberryService;
 * 
 * @Autowired
 * private UserxService userService;
 * 
 * @Autowired
 * private TimedPlaybackService timedPlaybackService;
 * 
 * @Autowired
 * private ModeConfigService modeConfigService;
 * 
 * @Autowired
 * private ClusterRepository clusterRepository;
 * 
 * private ObjectMapper objectMapper;
 * 
 * public Net createNet(String name) {
 * try {
 * Userx admin = userService.getUserByUsername("admin");
 * 
 * // Create and save the default playlist first
 * Playlist defaultPlaylist = new Playlist();
 * defaultPlaylist.setName(name + " Default Playlist");
 * defaultPlaylist.setOwner(admin);
 * defaultPlaylist = playlistService.savePlaylist(defaultPlaylist);
 * 
 * // Create the net first
 * Net net = new Net();
 * net.setName(name);
 * net.setDefaultPlaylist(defaultPlaylist);
 * 
 * // Create a new ModeConfig but DON'T save it separately
 * ModeConfig modeConfig = new ModeConfig();
 * net.setModeConfig(modeConfig);
 * 
 * // Let the cascade save the ModeConfig
 * net = netService.saveNet(net);
 * 
 * // Verify the ID is set
 * if (net.getId() == null) {
 * throw new RuntimeException(
 * "Net ID is null after saving. This indicates a persistence issue.");
 * }
 * 
 * return net;
 * } catch (Exception e) {
 * e.printStackTrace();
 * throw e;
 * }
 * }
 * 
 * @BeforeEach
 * public void setUp() {
 * objectMapper = new ObjectMapper();
 * objectMapper.registerModule(new JavaTimeModule());
 * 
 * clusterRepository.findAll().forEach(cluster -> {
 * clusterRepository.delete(cluster);
 * });
 * }
 * 
 * @Test
 * 
 * @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
 * void testCreateBaseCluster() throws Exception {
 * Userx admin = userService.getUserByUsername("admin");
 * assertNotNull(admin, "Admin user should not be null");
 * 
 * Net testNet = createNet("Test Net");
 * assertNotNull(testNet, "Test net should not be null");
 * 
 * Playlist testPlaylist = new Playlist();
 * testPlaylist.setName("Test Playlist");
 * testPlaylist.setOwner(admin);
 * testPlaylist = playlistService.savePlaylist(testPlaylist);
 * assertNotNull(testPlaylist, "Test playlist should not be null");
 * 
 * ClusterCreateDTO createDTO = new ClusterCreateDTO(
 * "Test Base Cluster", testNet.getId(), testPlaylist.getId(), new HashSet<>());
 * 
 * mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters")
 * .with(SecurityMockMvcRequestPostProcessors.csrf())
 * .contentType(MediaType.APPLICATION_JSON)
 * .content(objectMapper.writeValueAsString(createDTO)))
 * .andExpect(status().isCreated())
 * .andExpect(jsonPath("$.id").isNumber())
 * .andExpect(jsonPath("$.name").value("Test Base Cluster"))
 * .andExpect(jsonPath("$.netId").value(testNet.getId()))
 * .andExpect(jsonPath("$.playlistId").value(testPlaylist.getId()));
 * }
 * 
 * @Test
 * 
 * @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
 * void testCreateClusterWithEcoMode() throws Exception {
 * 
 * Userx admin = userService.getUserByUsername("admin");
 * assertNotNull(admin, "Admin user should not be null");
 * 
 * Net testNet = createNet("Test Net");
 * assertNotNull(testNet, "Test net should not be null");
 * 
 * Playlist testPlaylist = new Playlist();
 * testPlaylist.setName("Test Playlist");
 * testPlaylist.setOwner(admin);
 * testPlaylist = playlistService.savePlaylist(testPlaylist);
 * assertNotNull(testPlaylist, "Test playlist should not be null");
 * 
 * ModeConfigDTO modeConfigDTO = new ModeConfigDTO(
 * 30, // ecoTimeout
 * true, // eco
 * false, // nightMode
 * null, // nightStartTime
 * null, // nightEndTime
 * new ArrayList<>() // assignedTimedPlaybacks
 * );
 * 
 * ClusterCreateDTO createDTO = new ClusterCreateDTO(
 * "Test Eco Cluster", testNet.getId(), testPlaylist.getId(), null);
 * 
 * mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters")
 * .with(SecurityMockMvcRequestPostProcessors.csrf())
 * .contentType(MediaType.APPLICATION_JSON)
 * .content(objectMapper.writeValueAsString(createDTO)))
 * .andExpect(status().isCreated())
 * .andExpect(jsonPath("$.id").isNumber())
 * .andExpect(jsonPath("$.name").value("Test Eco Cluster"))
 * .andExpect(jsonPath("$.netId").value(testNet.getId()))
 * .andExpect(jsonPath("$.playlistId").value(testPlaylist.getId()));
 * 
 * // Now enable eco mode on the created cluster
 * Integer clusterId = 1; // Assuming this is the first cluster created
 * 
 * mockMvc.perform(MockMvcRequestBuilders.post(
 * "/api/clusters/{clusterId}/mode/eco", clusterId)
 * .with(SecurityMockMvcRequestPostProcessors.csrf())
 * .param("timeout", "30")
 * .contentType(MediaType.APPLICATION_JSON))
 * .andExpect(status().isOk())
 * .andExpect(jsonPath("$.modeConfig.eco").value(true))
 * .andExpect(jsonPath("$.modeConfig.timeout").value(30));
 * }
 * 
 * @Test
 * 
 * @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
 * void testCreateClusterWithTimedPlayback() throws Exception {
 * 
 * Userx admin = userService.getUserByUsername("admin");
 * assertNotNull(admin, "Admin user should not be null");
 * 
 * Net testNet = createNet("Test Net");
 * assertNotNull(testNet, "Test net should not be null");
 * Playlist testPlaylist = new Playlist();
 * testPlaylist.setName("Test Playlist");
 * testPlaylist.setOwner(admin);
 * testPlaylist = playlistService.savePlaylist(testPlaylist);
 * assertNotNull(testPlaylist, "Test playlist should not be null");
 * 
 * Playlist timedPlaylist = new Playlist();
 * timedPlaylist.setName("Timed Playlist");
 * timedPlaylist.setOwner(admin);
 * timedPlaylist = playlistService.savePlaylist(timedPlaylist);
 * assertNotNull(timedPlaylist, "Timed playlist should not be null");
 * 
 * // Create a base cluster first
 * ClusterCreateDTO createDTO = new ClusterCreateDTO(
 * "Test Timed Cluster", testNet.getId(), testPlaylist.getId(), null);
 * 
 * mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters")
 * .with(SecurityMockMvcRequestPostProcessors.csrf())
 * .contentType(MediaType.APPLICATION_JSON)
 * .content(objectMapper.writeValueAsString(createDTO)))
 * .andExpect(status().isCreated())
 * .andExpect(jsonPath("$.id").isNumber());
 * 
 * // Create a timed playback
 * TimedPlaybackCreateDTO timedPlaybackCreateDTO = new TimedPlaybackCreateDTO(
 * "Business Hours",
 * LocalTime.of(8, 0),
 * LocalTime.of(17, 0),
 * timedPlaylist.getId());
 * 
 * mockMvc.perform(MockMvcRequestBuilders.post("/api/timedplaybacks")
 * .with(SecurityMockMvcRequestPostProcessors.csrf())
 * .contentType(MediaType.APPLICATION_JSON)
 * .content(objectMapper.writeValueAsString(timedPlaybackCreateDTO)))
 * .andExpect(status().isCreated())
 * .andExpect(jsonPath("$.id").isNumber())
 * .andExpect(jsonPath("$.name").value("Business Hours"));
 * 
 * // Get the IDs of the created resources
 * Long clusterId = 1L; // Assuming this is the first cluster
 * Long timedPlaybackId = 1L; // Assuming this is the first timed playback
 * 
 * // Assign the timed playback to the cluster
 * mockMvc.perform(MockMvcRequestBuilders
 * .post("/api/clusters/{clusterId}/timedPlaybacks/{timedPlaybackId}",
 * clusterId, timedPlaybackId)
 * .with(SecurityMockMvcRequestPostProcessors.csrf())
 * .contentType(MediaType.APPLICATION_JSON))
 * .andExpect(status().isOk())
 * .andExpect(jsonPath("$.id").value(clusterId))
 * .andExpect(jsonPath("$.modeConfig.assignedTimedPlaybacks[0].id")
 * .value(timedPlaybackId));
 * }
 * 
 * @Test
 * 
 * @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN", "NET_ADMIN"
 * })
 * void testGetAllClusters() throws Exception {
 * 
 * Userx admin = userService.getUserByUsername("admin");
 * assertNotNull(admin, "Admin user should not be null");
 * 
 * Net testNet = createNet("Test Net");
 * assertNotNull(testNet, "Test net should not be null");
 * Playlist testPlaylist = new Playlist();
 * testPlaylist.setName("Test Playlist");
 * testPlaylist.setOwner(admin);
 * testPlaylist = playlistService.savePlaylist(testPlaylist);
 * assertNotNull(testPlaylist, "Test playlist should not be null");
 * 
 * Playlist secondPlaylist = new Playlist();
 * secondPlaylist.setName("Second Playlist");
 * secondPlaylist.setOwner(admin);
 * secondPlaylist = playlistService.savePlaylist(secondPlaylist);
 * assertNotNull(secondPlaylist, "Second playlist should not be null");
 * 
 * // Create a base cluster
 * Cluster baseCluster = new Cluster();
 * baseCluster.setName("Base Cluster");
 * baseCluster.setNet(testNet);
 * baseCluster.setDefaultPlaylist(testPlaylist);
 * ModeConfig baseConfig = new ModeConfig();
 * baseConfig.setEco(false);
 * baseConfig.setNightMode(false);
 * baseConfig.setAssignedTimedPlaybacks(new ArrayList<>());
 * baseCluster.setModeConfig(baseConfig);
 * baseCluster = clusterService.saveCluster(baseCluster);
 * assertNotNull(baseCluster, "Base cluster should not be null");
 * 
 * // Create a cluster with eco mode
 * Cluster ecoCluster = new Cluster();
 * ecoCluster.setName("Eco Cluster");
 * ecoCluster.setNet(testNet);
 * ecoCluster.setDefaultPlaylist(testPlaylist);
 * ModeConfig ecoConfig = new ModeConfig();
 * ecoConfig.setEco(true);
 * ecoConfig.setEcoTimeout(45);
 * ecoConfig.setNightMode(false);
 * ecoConfig.setAssignedTimedPlaybacks(new ArrayList<>());
 * ecoCluster.setModeConfig(ecoConfig);
 * ecoCluster = clusterService.saveCluster(ecoCluster);
 * assertNotNull(ecoCluster, "Eco cluster should not be null");
 * 
 * // Create a cluster with a timed playback
 * Cluster timedCluster = new Cluster();
 * timedCluster.setName("Timed Cluster");
 * timedCluster.setNet(testNet);
 * timedCluster.setDefaultPlaylist(testPlaylist);
 * ModeConfig timedConfig = new ModeConfig();
 * timedConfig.setEco(false);
 * timedConfig.setNightMode(false);
 * 
 * // Create a timed playback
 * TimedPlayback timedPlayback = new TimedPlayback();
 * timedPlayback.setName("Business Hours");
 * timedPlayback.setStartTime(LocalTime.of(8, 0));
 * timedPlayback.setEndTime(LocalTime.of(17, 0));
 * timedPlayback.setPlaylist(secondPlaylist);
 * timedPlayback = timedPlaybackService.saveTimedPlayback(timedPlayback);
 * 
 * timedConfig.setAssignedTimedPlaybacks(new ArrayList<>());
 * timedConfig.getAssignedTimedPlaybacks().add(timedPlayback);
 * timedCluster.setModeConfig(timedConfig);
 * timedCluster = clusterService.saveCluster(timedCluster);
 * assertNotNull(timedCluster, "Timed cluster should not be null");
 * 
 * Raspberry testRaspberry = new Raspberry();
 * testRaspberry.setWebAppLp(8080);
 * testRaspberry.setCluster(baseCluster);
 * testRaspberry.setAddress("127.0.0.1");
 * testRaspberry = raspberryService.saveRaspberry(testRaspberry);
 * assertNotNull(testRaspberry, "Test Raspberry should not be null");
 * 
 * Raspberry secondRaspberry = new Raspberry();
 * secondRaspberry.setWebAppLp(8081);
 * secondRaspberry.setCluster(ecoCluster);
 * secondRaspberry.setAddress("127.0.0.2");
 * secondRaspberry = raspberryService.saveRaspberry(secondRaspberry);
 * assertNotNull(secondRaspberry, "Second Raspberry should not be null");
 * 
 * if (baseCluster.getRaspberries() == null) {
 * baseCluster.setRaspberries(new HashSet<>());
 * }
 * baseCluster.getRaspberries().add(testRaspberry);
 * clusterService.saveCluster(baseCluster);
 * 
 * if (ecoCluster.getRaspberries() == null) {
 * ecoCluster.setRaspberries(new HashSet<>());
 * }
 * ecoCluster.getRaspberries().add(secondRaspberry);
 * clusterService.saveCluster(ecoCluster);
 * 
 * mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters")
 * .contentType(MediaType.APPLICATION_JSON))
 * .andExpect(status().isOk())
 * .andExpect(jsonPath("$[0].id").isNumber())
 * .andExpect(jsonPath("$[0].name").value("Base Cluster"))
 * .andExpect(jsonPath("$[1].id").isNumber())
 * .andExpect(jsonPath("$[1].name").value("Eco Cluster"))
 * .andExpect(jsonPath("$[1].modeConfig.eco").value(true))
 * .andExpect(jsonPath("$[1].modeConfig.timeout").value(45))
 * .andExpect(jsonPath("$[2].id").isNumber())
 * .andExpect(jsonPath("$[2].name").value("Timed Cluster"))
 * .andExpect(jsonPath("$[2].modeConfig.assignedTimedPlaybacks[0].name")
 * .value("Business Hours"));
 * }
 * 
 * @Test
 * 
 * @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
 * void testGetClustersByNet() throws Exception {
 * 
 * Userx admin = userService.getUserByUsername("admin");
 * assertNotNull(admin, "Admin user should not be null");
 * 
 * Net testNet = createNet("Test Net");
 * assertNotNull(testNet, "Test net should not be null");
 * 
 * Playlist testPlaylist = new Playlist();
 * testPlaylist.setName("Test Playlist");
 * testPlaylist.setOwner(admin);
 * testPlaylist = playlistService.savePlaylist(testPlaylist);
 * assertNotNull(testPlaylist, "Test playlist should not be null");
 * 
 * // Create a base cluster
 * Cluster baseCluster = new Cluster();
 * baseCluster.setName("Base Cluster");
 * baseCluster.setNet(testNet);
 * baseCluster.setDefaultPlaylist(testPlaylist);
 * ModeConfig baseConfig = new ModeConfig();
 * baseConfig.setAssignedTimedPlaybacks(new ArrayList<>());
 * baseCluster.setModeConfig(baseConfig);
 * baseCluster = clusterService.saveCluster(baseCluster);
 * 
 * // Create a cluster with eco mode
 * Cluster ecoCluster = new Cluster();
 * ecoCluster.setName("Eco Cluster");
 * ecoCluster.setNet(testNet);
 * ecoCluster.setDefaultPlaylist(testPlaylist);
 * ModeConfig ecoConfig = new ModeConfig();
 * ecoConfig.setEco(true);
 * ecoConfig.setEcoTimeout(45);
 * ecoConfig.setAssignedTimedPlaybacks(new ArrayList<>());
 * ecoCluster.setModeConfig(ecoConfig);
 * ecoCluster = clusterService.saveCluster(ecoCluster);
 * 
 * mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters/by-net/{netId}",
 * testNet.getId())
 * .contentType(MediaType.APPLICATION_JSON))
 * .andExpect(status().isOk())
 * .andExpect(jsonPath("$[0].netId").value(testNet.getId()))
 * .andExpect(jsonPath("$[1].netId").value(testNet.getId()));
 * }
 * 
 * @Test
 * 
 * @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
 * void testGetClusterById() throws Exception {
 * 
 * Userx admin = userService.getUserByUsername("admin");
 * assertNotNull(admin, "Admin user should not be null");
 * 
 * Net testNet = createNet("Test Net");
 * assertNotNull(testNet, "Test net should not be null");
 * 
 * Playlist testPlaylist = new Playlist();
 * testPlaylist.setName("Test Playlist");
 * testPlaylist.setOwner(admin);
 * testPlaylist = playlistService.savePlaylist(testPlaylist);
 * assertNotNull(testPlaylist, "Test playlist should not be null");
 * 
 * // Create a base cluster
 * Cluster baseCluster = new Cluster();
 * baseCluster.setName("Base Cluster");
 * baseCluster.setNet(testNet);
 * baseCluster.setDefaultPlaylist(testPlaylist);
 * ModeConfig baseConfig = new ModeConfig();
 * baseConfig.setAssignedTimedPlaybacks(new ArrayList<>());
 * baseCluster.setModeConfig(baseConfig);
 * baseCluster = clusterService.saveCluster(baseCluster);
 * assertNotNull(baseCluster, "Base cluster should not be null");
 * 
 * mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters/{id}",
 * baseCluster.getId())
 * .contentType(MediaType.APPLICATION_JSON))
 * .andExpect(status().isOk())
 * .andExpect(jsonPath("$.id").value(baseCluster.getId()))
 * .andExpect(jsonPath("$.name").value("Base Cluster"))
 * .andExpect(jsonPath("$.netId").value(testNet.getId()))
 * .andExpect(jsonPath("$.playlistId").value(testPlaylist.getId()));
 * }
 * 
 * @Test
 * 
 * @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
 * void testUpdateCluster() throws Exception {
 * 
 * Userx admin = userService.getUserByUsername("admin");
 * assertNotNull(admin, "Admin user should not be null");
 * 
 * Net testNet = createNet("Test Net");
 * assertNotNull(testNet, "Test net should not be null");
 * 
 * Playlist testPlaylist = new Playlist();
 * testPlaylist.setName("Test Playlist");
 * testPlaylist.setOwner(admin);
 * testPlaylist = playlistService.savePlaylist(testPlaylist);
 * assertNotNull(testPlaylist, "Test playlist should not be null");
 * 
 * // Create a base cluster
 * Cluster baseCluster = new Cluster();
 * baseCluster.setName("Base Cluster");
 * baseCluster.setNet(testNet);
 * baseCluster.setDefaultPlaylist(testPlaylist);
 * ModeConfig baseConfig = new ModeConfig();
 * baseConfig.setAssignedTimedPlaybacks(new ArrayList<>());
 * baseCluster.setModeConfig(baseConfig);
 * baseCluster = clusterService.saveCluster(baseCluster);
 * assertNotNull(baseCluster, "Base cluster should not be null");
 * 
 * // Create update DTO
 * ClusterDTO updateDTO = new ClusterDTO(
 * baseCluster.getId(),
 * "Updated Base Cluster",
 * new NetDTO(testNet.getId(), testNet.getName(), null, null, null),
 * new PlaylistDTO(testPlaylist.getId(), testPlaylist.getName(), null, true,
 * State.PUBLIC,
 * null),
 * null,
 * new HashSet<>(),
 * new ModeConfigDTO(null, false, false, null, null, new ArrayList<>()));
 * 
 * mockMvc.perform(MockMvcRequestBuilders.put("/api/clusters/{id}",
 * baseCluster.getId())
 * .with(SecurityMockMvcRequestPostProcessors.csrf())
 * .contentType(MediaType.APPLICATION_JSON)
 * .content(objectMapper.writeValueAsString(updateDTO)))
 * .andExpect(status().isOk())
 * .andExpect(jsonPath("$.id").value(baseCluster.getId()))
 * .andExpect(jsonPath("$.name").value("Updated Base Cluster"));
 * }
 * 
 * @Test
 * 
 * @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
 * void testDeleteCluster() throws Exception {
 * Userx admin = userService.getUserByUsername("admin");
 * assertNotNull(admin, "Admin user should not be null");
 * 
 * Net testNet = createNet("Test Net");
 * assertNotNull(testNet, "Test net should not be null");
 * 
 * Playlist testPlaylist = new Playlist();
 * testPlaylist.setName("Test Playlist");
 * testPlaylist.setOwner(admin);
 * testPlaylist = playlistService.savePlaylist(testPlaylist);
 * assertNotNull(testPlaylist, "Test playlist should not be null");
 * 
 * // Create a base cluster
 * Cluster baseCluster = new Cluster();
 * baseCluster.setName("Base Cluster");
 * baseCluster.setNet(testNet);
 * baseCluster.setDefaultPlaylist(testPlaylist);
 * ModeConfig baseConfig = new ModeConfig();
 * baseConfig.setAssignedTimedPlaybacks(new ArrayList<>());
 * baseCluster.setModeConfig(baseConfig);
 * baseCluster = clusterService.saveCluster(baseCluster);
 * assertNotNull(baseCluster, "Base cluster should not be null");
 * 
 * mockMvc.perform(MockMvcRequestBuilders.delete("/api/clusters/{id}",
 * baseCluster.getId())
 * .with(SecurityMockMvcRequestPostProcessors.csrf())
 * .contentType(MediaType.APPLICATION_JSON))
 * .andExpect(status().isNoContent());
 * 
 * mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters/{id}",
 * baseCluster.getId())
 * .contentType(MediaType.APPLICATION_JSON))
 * .andExpect(status().isNotFound());
 * }
 * 
 * @Test
 * 
 * @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
 * void testMoveRaspberry() throws Exception {
 * 
 * Userx admin = userService.getUserByUsername("admin");
 * assertNotNull(admin, "Admin user should not be null");
 * 
 * Net testNet = createNet("Test Net");
 * assertNotNull(testNet, "Test net should not be null");
 * 
 * Playlist testPlaylist = new Playlist();
 * testPlaylist.setName("Test Playlist");
 * testPlaylist.setOwner(admin);
 * testPlaylist = playlistService.savePlaylist(testPlaylist);
 * assertNotNull(testPlaylist, "Test playlist should not be null");
 * 
 * // Create a base cluster
 * Cluster baseCluster = new Cluster();
 * baseCluster.setName("Base Cluster");
 * baseCluster.setNet(testNet);
 * baseCluster.setDefaultPlaylist(testPlaylist);
 * ModeConfig baseConfig = new ModeConfig();
 * baseConfig.setAssignedTimedPlaybacks(new ArrayList<>());
 * baseCluster.setModeConfig(baseConfig);
 * baseCluster = clusterService.saveCluster(baseCluster);
 * assertNotNull(baseCluster, "Base cluster should not be null");
 * 
 * // Create a second cluster with eco mode
 * Cluster ecoCluster = new Cluster();
 * ecoCluster.setName("Eco Cluster");
 * ecoCluster.setNet(testNet);
 * ecoCluster.setDefaultPlaylist(testPlaylist);
 * ModeConfig ecoConfig = new ModeConfig();
 * ecoConfig.setEco(true);
 * ecoConfig.setEcoTimeout(45);
 * ecoConfig.setAssignedTimedPlaybacks(new ArrayList<>());
 * ecoCluster.setModeConfig(ecoConfig);
 * ecoCluster = clusterService.saveCluster(ecoCluster);
 * assertNotNull(ecoCluster, "Eco cluster should not be null");
 * 
 * Raspberry testRaspberry = new Raspberry();
 * testRaspberry.setWebAppLp(8080);
 * testRaspberry.setCluster(baseCluster);
 * testRaspberry.setAddress("127.0.0.1");
 * testRaspberry = raspberryService.saveRaspberry(testRaspberry);
 * assertNotNull(testRaspberry, "Test Raspberry should not be null");
 * 
 * Set<Raspberry> baseRaspberries = new HashSet<>();
 * baseRaspberries.add(testRaspberry);
 * baseCluster.setRaspberries(baseRaspberries);
 * clusterService.saveCluster(baseCluster);
 * 
 * mockMvc.perform(MockMvcRequestBuilders
 * .post("/api/clusters/{sourceId}/move-raspberry/{raspberryId}/to/{targetId}",
 * baseCluster.getId(), testRaspberry.getId(), ecoCluster.getId())
 * .with(SecurityMockMvcRequestPostProcessors.csrf())
 * .contentType(MediaType.APPLICATION_JSON))
 * .andExpect(status().isOk())
 * .andExpect(jsonPath("$.id").value(ecoCluster.getId()))
 * .andExpect(jsonPath("$.rasperryIds[0]").value(testRaspberry.getId()));
 * }
 * 
 * @Test
 * 
 * @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
 * void testMergeClusters() throws Exception {
 * 
 * Userx admin = userService.getUserByUsername("admin");
 * assertNotNull(admin, "Admin user should not be null");
 * 
 * Net testNet = createNet("Test Net");
 * assertNotNull(testNet, "Test net should not be null");
 * 
 * Playlist testPlaylist = new Playlist();
 * testPlaylist.setName("Test Playlist");
 * testPlaylist.setOwner(admin);
 * testPlaylist = playlistService.savePlaylist(testPlaylist);
 * assertNotNull(testPlaylist, "Test playlist should not be null");
 * 
 * // Create a base cluster
 * Cluster baseCluster = new Cluster();
 * baseCluster.setName("Base Cluster");
 * baseCluster.setNet(testNet);
 * baseCluster.setDefaultPlaylist(testPlaylist);
 * ModeConfig baseConfig = new ModeConfig();
 * baseConfig.setAssignedTimedPlaybacks(new ArrayList<>());
 * baseCluster.setModeConfig(baseConfig);
 * baseCluster = clusterService.saveCluster(baseCluster);
 * assertNotNull(baseCluster, "Base cluster should not be null");
 * 
 * // Create a second cluster with eco mode
 * Cluster ecoCluster = new Cluster();
 * ecoCluster.setName("Eco Cluster");
 * ecoCluster.setNet(testNet);
 * ecoCluster.setDefaultPlaylist(testPlaylist);
 * ModeConfig ecoConfig = new ModeConfig();
 * ecoConfig.setEco(true);
 * ecoConfig.setEcoTimeout(45);
 * ecoConfig.setAssignedTimedPlaybacks(new ArrayList<>());
 * ecoCluster.setModeConfig(ecoConfig);
 * ecoCluster = clusterService.saveCluster(ecoCluster);
 * assertNotNull(ecoCluster, "Eco cluster should not be null");
 * 
 * Raspberry testRaspberry = new Raspberry();
 * testRaspberry.setWebAppLp(8080);
 * testRaspberry.setCluster(baseCluster);
 * testRaspberry.setAddress("127.0.0.1");
 * testRaspberry = raspberryService.saveRaspberry(testRaspberry);
 * assertNotNull(testRaspberry, "Test Raspberry should not be null");
 * 
 * Raspberry secondRaspberry = new Raspberry();
 * secondRaspberry.setWebAppLp(8081);
 * secondRaspberry.setCluster(ecoCluster);
 * secondRaspberry.setAddress("127.0.0.2");
 * secondRaspberry = raspberryService.saveRaspberry(secondRaspberry);
 * assertNotNull(secondRaspberry, "Second Raspberry should not be null");
 * 
 * Set<Raspberry> baseRaspberries = new HashSet<>();
 * baseRaspberries.add(testRaspberry);
 * baseCluster.setRaspberries(baseRaspberries);
 * clusterService.saveCluster(baseCluster);
 * 
 * Set<Raspberry> ecoRaspberries = new HashSet<>();
 * ecoRaspberries.add(secondRaspberry);
 * ecoCluster.setRaspberries(ecoRaspberries);
 * clusterService.saveCluster(ecoCluster);
 * 
 * mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters/merge")
 * .with(SecurityMockMvcRequestPostProcessors.csrf())
 * .param("sourceClusterId", ecoCluster.getId().toString())
 * .param("targetClusterId", baseCluster.getId().toString())
 * .param("useSourcePlaylist", "false")
 * .contentType(MediaType.APPLICATION_JSON))
 * .andExpect(status().isOk())
 * .andExpect(jsonPath("$.id").value(baseCluster.getId()));
 * 
 * mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters/{id}",
 * ecoCluster.getId())
 * .contentType(MediaType.APPLICATION_JSON))
 * .andExpect(status().isNotFound());
 * }
 * 
 * @Test
 * 
 * @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
 * void testSplitCluster() throws Exception {
 * 
 * Userx admin = userService.getUserByUsername("admin");
 * assertNotNull(admin, "Admin user should not be null");
 * 
 * Net testNet = createNet("Test Net");
 * assertNotNull(testNet, "Test net should not be null");
 * 
 * Playlist testPlaylist = new Playlist();
 * testPlaylist.setName("Test Playlist");
 * testPlaylist.setOwner(admin);
 * testPlaylist = playlistService.savePlaylist(testPlaylist);
 * assertNotNull(testPlaylist, "Test playlist should not be null");
 * 
 * // Create a base cluster
 * Cluster baseCluster = new Cluster();
 * baseCluster.setName("Base Cluster");
 * baseCluster.setNet(testNet);
 * baseCluster.setDefaultPlaylist(testPlaylist);
 * ModeConfig baseConfig = new ModeConfig();
 * baseConfig.setAssignedTimedPlaybacks(new ArrayList<>());
 * baseCluster.setModeConfig(baseConfig);
 * baseCluster = clusterService.saveCluster(baseCluster);
 * assertNotNull(baseCluster, "Base cluster should not be null");
 * 
 * Raspberry testRaspberry = new Raspberry();
 * testRaspberry.setWebAppLp(8080);
 * testRaspberry.setCluster(baseCluster);
 * testRaspberry.setAddress("127.0.0.1");
 * testRaspberry = raspberryService.saveRaspberry(testRaspberry);
 * assertNotNull(testRaspberry, "Test Raspberry should not be null");
 * 
 * Set<Raspberry> baseRaspberries = new HashSet<>();
 * baseRaspberries.add(testRaspberry);
 * baseCluster.setRaspberries(baseRaspberries);
 * clusterService.saveCluster(baseCluster);
 * 
 * ClusterCreateDTO newClusterDTO = new ClusterCreateDTO(
 * "Split Cluster", testNet.getId(), testPlaylist.getId(), null);
 * 
 * mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters/split")
 * .with(SecurityMockMvcRequestPostProcessors.csrf())
 * .param("sourceClusterId", baseCluster.getId().toString())
 * .param("useSourcePlaylist", "true")
 * .param("raspberryIds", testRaspberry.getId().toString())
 * .contentType(MediaType.APPLICATION_JSON)
 * .content(objectMapper.writeValueAsString(newClusterDTO)))
 * .andExpect(status().isOk())
 * .andExpect(jsonPath("$.name").value("Split Cluster"))
 * .andExpect(jsonPath("$.rasperryIds[0]").value(testRaspberry.getId()));
 * }
 * 
 * @Test
 * 
 * @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
 * void testAssignTimedPlaybackToCluster() throws Exception {
 * 
 * Userx admin = userService.getUserByUsername("admin");
 * assertNotNull(admin, "Admin user should not be null");
 * 
 * Net testNet = createNet("Test Net");
 * assertNotNull(testNet, "Test net should not be null");
 * 
 * // Create playlists
 * Playlist defaultPlaylist = new Playlist();
 * defaultPlaylist.setName("Default Playlist");
 * defaultPlaylist.setOwner(admin);
 * defaultPlaylist = playlistService.savePlaylist(defaultPlaylist);
 * assertNotNull(defaultPlaylist, "Default playlist should not be null");
 * 
 * Playlist timedPlaylist = new Playlist();
 * timedPlaylist.setName("Timed Playlist");
 * timedPlaylist.setOwner(admin);
 * timedPlaylist = playlistService.savePlaylist(timedPlaylist);
 * assertNotNull(timedPlaylist, "Timed playlist should not be null");
 * 
 * // Create a TimedPlayback
 * TimedPlayback timedPlayback = new TimedPlayback();
 * timedPlayback.setName("Test Timed Playback");
 * timedPlayback.setStartTime(LocalTime.of(8, 0));
 * timedPlayback.setEndTime(LocalTime.of(17, 0));
 * timedPlayback.setPlaylist(timedPlaylist);
 * timedPlayback = timedPlaybackService.saveTimedPlayback(timedPlayback);
 * assertNotNull(timedPlayback, "TimedPlayback should not be null");
 * 
 * // Create a base cluster
 * Cluster baseCluster = new Cluster();
 * baseCluster.setName("Base Cluster");
 * baseCluster.setNet(testNet);
 * baseCluster.setDefaultPlaylist(defaultPlaylist);
 * ModeConfig modeConfig = new ModeConfig();
 * modeConfig.setAssignedTimedPlaybacks(new ArrayList<>());
 * baseCluster.setModeConfig(modeConfig);
 * baseCluster = clusterService.saveCluster(baseCluster);
 * assertNotNull(baseCluster, "Base cluster should not be null");
 * assertNotNull(baseCluster.getModeConfig(), "Mode config should not be null");
 * 
 * // Call API endpoint to assign TimedPlayback to Cluster
 * mockMvc.perform(MockMvcRequestBuilders
 * .post("/api/clusters/{clusterId}/timedPlaybacks/{timedPlaybackId}",
 * baseCluster.getId(), timedPlayback.getId())
 * .with(SecurityMockMvcRequestPostProcessors.csrf())
 * .contentType(MediaType.APPLICATION_JSON))
 * .andExpect(status().isOk())
 * .andExpect(jsonPath("$.id").value(baseCluster.getId()))
 * .andExpect(jsonPath("$.name").value("Base Cluster"));
 * 
 * // Verify the TimedPlayback was assigned to the cluster's ModeConfig
 * ModeConfig updatedConfig =
 * modeConfigService.getModeConfig(baseCluster.getModeConfig().getId());
 * assertFalse(updatedConfig.getAssignedTimedPlaybacks().isEmpty(),
 * "TimedPlayback list should not be empty");
 * }
 * 
 * @Test
 * 
 * @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
 * void testUnassignTimedPlaybackFromCluster() throws Exception {
 * 
 * Userx admin = userService.getUserByUsername("admin");
 * assertNotNull(admin, "Admin user should not be null");
 * 
 * Net testNet = createNet("Test Net");
 * assertNotNull(testNet, "Test net should not be null");
 * 
 * // Create playlists
 * Playlist defaultPlaylist = new Playlist();
 * defaultPlaylist.setName("Default Playlist");
 * defaultPlaylist.setOwner(admin);
 * defaultPlaylist = playlistService.savePlaylist(defaultPlaylist);
 * assertNotNull(defaultPlaylist, "Default playlist should not be null");
 * 
 * Playlist timedPlaylist = new Playlist();
 * timedPlaylist.setName("Timed Playlist");
 * timedPlaylist.setOwner(admin);
 * timedPlaylist = playlistService.savePlaylist(timedPlaylist);
 * assertNotNull(timedPlaylist, "Timed playlist should not be null");
 * 
 * // Create a TimedPlayback
 * TimedPlayback timedPlayback = new TimedPlayback();
 * timedPlayback.setName("Test Timed Playback");
 * timedPlayback.setStartTime(LocalTime.of(8, 0));
 * timedPlayback.setEndTime(LocalTime.of(17, 0));
 * timedPlayback.setPlaylist(timedPlaylist);
 * timedPlayback = timedPlaybackService.saveTimedPlayback(timedPlayback);
 * assertNotNull(timedPlayback, "TimedPlayback should not be null");
 * 
 * // Create a base cluster
 * Cluster baseCluster = new Cluster();
 * baseCluster.setName("Base Cluster");
 * baseCluster.setNet(testNet);
 * baseCluster.setDefaultPlaylist(defaultPlaylist);
 * ModeConfig modeConfig = new ModeConfig();
 * modeConfig.setAssignedTimedPlaybacks(new ArrayList<>());
 * baseCluster.setModeConfig(modeConfig);
 * baseCluster = clusterService.saveCluster(baseCluster);
 * assertNotNull(baseCluster, "Base cluster should not be null");
 * assertNotNull(baseCluster.getModeConfig(), "Mode config should not be null");
 * 
 * // Assign TimedPlayback to cluster
 * modeConfigService.assignTimedPlayback(baseCluster.getModeConfig().getId(),
 * timedPlayback.getId());
 * 
 * // Verify TimedPlayback is assigned
 * ModeConfig config =
 * modeConfigService.getModeConfig(baseCluster.getModeConfig().getId());
 * assertFalse(config.getAssignedTimedPlaybacks().isEmpty(),
 * "TimedPlayback list should not be empty before unassigning");
 * 
 * // Call API endpoint to unassign TimedPlayback from Cluster
 * mockMvc.perform(MockMvcRequestBuilders
 * .delete("/api/clusters/{clusterId}/timedPlaybacks/{timedPlaybackId}",
 * baseCluster.getId(), timedPlayback.getId())
 * .with(SecurityMockMvcRequestPostProcessors.csrf())
 * .contentType(MediaType.APPLICATION_JSON))
 * .andExpect(status().isOk())
 * .andExpect(jsonPath("$.id").value(baseCluster.getId()))
 * .andExpect(jsonPath("$.name").value("Base Cluster"));
 * }
 * }
 * 
 */