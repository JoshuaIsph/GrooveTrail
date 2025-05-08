package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.mappers.ClusterCreateMapper;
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

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class ClusterControllerIntegrationTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ClusterService clusterService;

        @Autowired
        private NetService netService;

        @Autowired
        private PlaylistService playlistService;

        @Autowired
        private RaspberryService raspberryService;

        @Autowired
        private UserxService userService;

        @Autowired
        private ClusterRepository clusterRepository;

        private ObjectMapper objectMapper;

        @BeforeEach
        public void setUp() {
                objectMapper = new ObjectMapper();
                objectMapper.registerModule(new JavaTimeModule());

                clusterRepository.findAll().forEach(cluster -> {
                        clusterRepository.delete(cluster);
                });
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testCreateBaseCluster() throws Exception {

                Userx admin = userService.getUserByUsername("admin");
                assertNotNull(admin, "Admin user should not be null");

                Net testNet = new Net();
                testNet.setName("Test Net");
                testNet = netService.saveNet(testNet);
                assertNotNull(testNet, "Test net should not be null");

                Playlist testPlaylist = new Playlist();
                testPlaylist.setName("Test Playlist");
                testPlaylist.setOwner(admin);
                testPlaylist = playlistService.savePlaylist(testPlaylist);
                assertNotNull(testPlaylist, "Test playlist should not be null");

                ClusterBaseCreateDTO createDTO = new ClusterBaseCreateDTO(
                                "Test Base Cluster", testNet.getId(), testPlaylist.getId());

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createDTO)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").isNumber())
                                .andExpect(jsonPath("$.name").value("Test Base Cluster"))
                                .andExpect(jsonPath("$.netId").value(testNet.getId()))
                                .andExpect(jsonPath("$.playlistId").value(testPlaylist.getId()))
                                .andExpect(jsonPath("$.type").value("BASE"));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testCreateEcoCluster() throws Exception {

                Userx admin = userService.getUserByUsername("admin");
                assertNotNull(admin, "Admin user should not be null");

                Net testNet = new Net();
                testNet.setName("Test Net");
                testNet = netService.saveNet(testNet);
                assertNotNull(testNet, "Test net should not be null");

                Playlist testPlaylist = new Playlist();
                testPlaylist.setName("Test Playlist");
                testPlaylist.setOwner(admin);
                testPlaylist = playlistService.savePlaylist(testPlaylist);
                assertNotNull(testPlaylist, "Test playlist should not be null");

                ClusterEcoCreateDTO createDTO = new ClusterEcoCreateDTO(
                                "Test Eco Cluster", testNet.getId(), testPlaylist.getId(), 30);

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createDTO)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").isNumber())
                                .andExpect(jsonPath("$.name").value("Test Eco Cluster"))
                                .andExpect(jsonPath("$.netId").value(testNet.getId()))
                                .andExpect(jsonPath("$.playlistId").value(testPlaylist.getId()))
                                .andExpect(jsonPath("$.timeoutDuration").value(30))
                                .andExpect(jsonPath("$.type").value("ClusterEcoDTO"));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testCreateTimedCluster() throws Exception {

                Userx admin = userService.getUserByUsername("admin");
                assertNotNull(admin, "Admin user should not be null");

                Net testNet = new Net();
                testNet.setName("Test Net");
                testNet = netService.saveNet(testNet);
                assertNotNull(testNet, "Test net should not be null");
                Playlist testPlaylist = new Playlist();
                testPlaylist.setName("Test Playlist");
                testPlaylist.setOwner(admin);
                testPlaylist = playlistService.savePlaylist(testPlaylist);
                assertNotNull(testPlaylist, "Test playlist should not be null");

                Playlist secondPlaylist = new Playlist();
                secondPlaylist.setName("Second Playlist");
                secondPlaylist.setOwner(admin);
                secondPlaylist = playlistService.savePlaylist(secondPlaylist);
                assertNotNull(secondPlaylist, "Second playlist should not be null");

                ClusterTimedCreateDTO createDTO = new ClusterTimedCreateDTO(
                                "Test Timed Cluster",
                                testNet.getId(),
                                testPlaylist.getId(),
                                Timestamp.valueOf(LocalDateTime.of(LocalDate.now(), LocalTime.of(8, 0))),
                                Timestamp.valueOf(LocalDateTime.of(LocalDate.now(), LocalTime.of(17, 0))),
                                secondPlaylist.getId());

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createDTO)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").isNumber())
                                .andExpect(jsonPath("$.name").value("Test Timed Cluster"))
                                .andExpect(jsonPath("$.netId").value(testNet.getId()))
                                .andExpect(jsonPath("$.playlistId").value(testPlaylist.getId()))
                                .andExpect(jsonPath("$.startTime").exists())
                                .andExpect(jsonPath("$.endTime").exists())
                                .andExpect(jsonPath("$.timedPlaylistId").value(secondPlaylist.getId()))
                                .andExpect(jsonPath("$.type").value("ClusterTimedDTO"));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN", "NET_ADMIN" })
        void testGetAllClusters() throws Exception {

                Userx admin = userService.getUserByUsername("admin");
                assertNotNull(admin, "Admin user should not be null");

                Net testNet = new Net();
                testNet.setName("Test Net");
                testNet = netService.saveNet(testNet);
                assertNotNull(testNet, "Test net should not be null");
                Playlist testPlaylist = new Playlist();
                testPlaylist.setName("Test Playlist");
                testPlaylist.setOwner(admin);
                testPlaylist = playlistService.savePlaylist(testPlaylist);
                assertNotNull(testPlaylist, "Test playlist should not be null");

                Playlist secondPlaylist = new Playlist();
                secondPlaylist.setName("Second Playlist");
                secondPlaylist.setOwner(admin);
                secondPlaylist = playlistService.savePlaylist(secondPlaylist);
                assertNotNull(secondPlaylist, "Second playlist should not be null");

                Cluster baseCluster = new Cluster();
                baseCluster.setName("Base Cluster");
                baseCluster.setNet(testNet);
                baseCluster.setDefaultPlaylist(testPlaylist);
                baseCluster = clusterService.saveCluster(baseCluster);
                assertNotNull(baseCluster, "Base cluster should not be null");

                EcoCluster ecoCluster = new EcoCluster();
                ecoCluster.setName("Eco Cluster");
                ecoCluster.setNet(testNet);
                ecoCluster.setDefaultPlaylist(testPlaylist);
                ecoCluster.setTimeoutDuration(45);
                ecoCluster = (EcoCluster) clusterService.saveCluster(ecoCluster);
                assertNotNull(ecoCluster, "Eco cluster should not be null");

                TimedPlaybackCluster timedCluster = new TimedPlaybackCluster();
                timedCluster.setName("Timed Cluster");
                timedCluster.setNet(testNet);
                timedCluster.setDefaultPlaylist(testPlaylist);
                timedCluster.setTimedPlaylist(secondPlaylist);
                timedCluster.setStartTime(Timestamp.valueOf(LocalDateTime.of(LocalDate.now(), LocalTime.of(8, 0))));
                timedCluster.setEndTime(Timestamp.valueOf(LocalDateTime.of(LocalDate.now(), LocalTime.of(17, 0))));
                timedCluster = (TimedPlaybackCluster) clusterService.saveCluster(timedCluster);
                assertNotNull(timedCluster, "Timed cluster should not be null");

                Raspberry testRaspberry = new Raspberry();
                testRaspberry.setWebAppLp(8080);
                testRaspberry.setCluster(baseCluster);
                testRaspberry.setAddress("127.0.0.1");
                testRaspberry = raspberryService.saveRaspberry(testRaspberry);
                assertNotNull(testRaspberry, "Test Raspberry should not be null");

                Raspberry secondRaspberry = new Raspberry();
                secondRaspberry.setWebAppLp(8081);
                secondRaspberry.setCluster(ecoCluster);
                secondRaspberry.setAddress("127.0.0.2");
                secondRaspberry = raspberryService.saveRaspberry(secondRaspberry);
                assertNotNull(secondRaspberry, "Second Raspberry should not be null");

                if (baseCluster.getRaspberries() == null) {
                        baseCluster.setRaspberries(new HashSet<>());
                }
                baseCluster.getRaspberries().add(testRaspberry);
                clusterService.saveCluster(baseCluster);

                if (ecoCluster.getRaspberries() == null) {
                        ecoCluster.setRaspberries(new HashSet<>());
                }
                ecoCluster.getRaspberries().add(secondRaspberry);
                clusterService.saveCluster(ecoCluster);

                mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].id").isNumber())
                                .andExpect(jsonPath("$[0].name").value("Base Cluster"))
                                .andExpect(jsonPath("$[1].id").isNumber())
                                .andExpect(jsonPath("$[1].name").value("Eco Cluster"))
                                .andExpect(jsonPath("$[2].id").isNumber())
                                .andExpect(jsonPath("$[2].name").value("Timed Cluster"));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testGetClustersByNet() throws Exception {

                Userx admin = userService.getUserByUsername("admin");
                assertNotNull(admin, "Admin user should not be null");

                Net testNet = new Net();
                testNet.setName("Test Net");
                testNet = netService.saveNet(testNet);
                assertNotNull(testNet, "Test net should not be null");

                Playlist testPlaylist = new Playlist();
                testPlaylist.setName("Test Playlist");
                testPlaylist.setOwner(admin);
                testPlaylist = playlistService.savePlaylist(testPlaylist);
                assertNotNull(testPlaylist, "Test playlist should not be null");

                Cluster baseCluster = new Cluster();
                baseCluster.setName("Base Cluster");
                baseCluster.setNet(testNet);
                baseCluster.setDefaultPlaylist(testPlaylist);
                baseCluster = clusterService.saveCluster(baseCluster);

                EcoCluster ecoCluster = new EcoCluster();
                ecoCluster.setName("Eco Cluster");
                ecoCluster.setNet(testNet);
                ecoCluster.setDefaultPlaylist(testPlaylist);
                ecoCluster.setTimeoutDuration(45);
                ecoCluster = (EcoCluster) clusterService.saveCluster(ecoCluster);

                mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters/by-net/{netId}", testNet.getId())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].netId").value(testNet.getId()))
                                .andExpect(jsonPath("$[1].netId").value(testNet.getId()));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testGetClusterById() throws Exception {

                Userx admin = userService.getUserByUsername("admin");
                assertNotNull(admin, "Admin user should not be null");

                Net testNet = new Net();
                testNet.setName("Test Net");
                testNet = netService.saveNet(testNet);
                assertNotNull(testNet, "Test net should not be null");

                Playlist testPlaylist = new Playlist();
                testPlaylist.setName("Test Playlist");
                testPlaylist.setOwner(admin);
                testPlaylist = playlistService.savePlaylist(testPlaylist);
                assertNotNull(testPlaylist, "Test playlist should not be null");

                Cluster baseCluster = new Cluster();
                baseCluster.setName("Base Cluster");
                baseCluster.setNet(testNet);
                baseCluster.setDefaultPlaylist(testPlaylist);
                baseCluster = clusterService.saveCluster(baseCluster);
                assertNotNull(baseCluster, "Base cluster should not be null");

                mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters/{id}", baseCluster.getId())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(baseCluster.getId()))
                                .andExpect(jsonPath("$.name").value("Base Cluster"))
                                .andExpect(jsonPath("$.netId").value(testNet.getId()))
                                .andExpect(jsonPath("$.playlistId").value(testPlaylist.getId()))
                                .andExpect(jsonPath("$.type").value("BASE"));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testUpdateCluster() throws Exception {

                Userx admin = userService.getUserByUsername("admin");
                assertNotNull(admin, "Admin user should not be null");

                Net testNet = new Net();
                testNet.setName("Test Net");
                testNet = netService.saveNet(testNet);
                assertNotNull(testNet, "Test net should not be null");

                Playlist testPlaylist = new Playlist();
                testPlaylist.setName("Test Playlist");
                testPlaylist.setOwner(admin);
                testPlaylist = playlistService.savePlaylist(testPlaylist);
                assertNotNull(testPlaylist, "Test playlist should not be null");

                Cluster baseCluster = new Cluster();
                baseCluster.setName("Base Cluster");
                baseCluster.setNet(testNet);
                baseCluster.setDefaultPlaylist(testPlaylist);
                baseCluster = clusterService.saveCluster(baseCluster);
                assertNotNull(baseCluster, "Base cluster should not be null");

                ClusterBaseDTO updateDTO = new ClusterBaseDTO(
                                baseCluster.getId(),
                                "Updated Base Cluster",
                                testNet.getId(),
                                testPlaylist.getId(),
                                new HashSet<>());

                mockMvc.perform(MockMvcRequestBuilders.put("/api/clusters")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateDTO)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(baseCluster.getId()))
                                .andExpect(jsonPath("$.name").value("Updated Base Cluster"));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testDeleteCluster() throws Exception {
                Userx admin = userService.getUserByUsername("admin");
                assertNotNull(admin, "Admin user should not be null");

                Net testNet = new Net();
                testNet.setName("Test Net");
                testNet = netService.saveNet(testNet);
                assertNotNull(testNet, "Test net should not be null");

                Playlist testPlaylist = new Playlist();
                testPlaylist.setName("Test Playlist");
                testPlaylist.setOwner(admin);
                testPlaylist = playlistService.savePlaylist(testPlaylist);
                assertNotNull(testPlaylist, "Test playlist should not be null");

                Cluster baseCluster = new Cluster();
                baseCluster.setName("Base Cluster");
                baseCluster.setNet(testNet);
                baseCluster.setDefaultPlaylist(testPlaylist);
                baseCluster = clusterService.saveCluster(baseCluster);
                assertNotNull(baseCluster, "Base cluster should not be null");

                mockMvc.perform(MockMvcRequestBuilders.delete("/api/clusters/{id}", baseCluster.getId())
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNoContent());

                mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters/{id}", baseCluster.getId())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound());
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testMoveRaspberry() throws Exception {

                Userx admin = userService.getUserByUsername("admin");
                assertNotNull(admin, "Admin user should not be null");

                Net testNet = new Net();
                testNet.setName("Test Net");
                testNet = netService.saveNet(testNet);
                assertNotNull(testNet, "Test net should not be null");

                Playlist testPlaylist = new Playlist();
                testPlaylist.setName("Test Playlist");
                testPlaylist.setOwner(admin);
                testPlaylist = playlistService.savePlaylist(testPlaylist);
                assertNotNull(testPlaylist, "Test playlist should not be null");

                Cluster baseCluster = new Cluster();
                baseCluster.setName("Base Cluster");
                baseCluster.setNet(testNet);
                baseCluster.setDefaultPlaylist(testPlaylist);
                baseCluster = clusterService.saveCluster(baseCluster);
                assertNotNull(baseCluster, "Base cluster should not be null");

                EcoCluster ecoCluster = new EcoCluster();
                ecoCluster.setName("Eco Cluster");
                ecoCluster.setNet(testNet);
                ecoCluster.setDefaultPlaylist(testPlaylist);
                ecoCluster.setTimeoutDuration(45);
                ecoCluster = (EcoCluster) clusterService.saveCluster(ecoCluster);
                assertNotNull(ecoCluster, "Eco cluster should not be null");

                Raspberry testRaspberry = new Raspberry();
                testRaspberry.setWebAppLp(8080);
                testRaspberry.setCluster(baseCluster);
                testRaspberry.setAddress("127.0.0.1");
                testRaspberry = raspberryService.saveRaspberry(testRaspberry);
                assertNotNull(testRaspberry, "Test Raspberry should not be null");

                Set<Raspberry> baseRaspberries = new HashSet<>();
                baseRaspberries.add(testRaspberry);
                baseCluster.setRaspberries(baseRaspberries);
                clusterService.saveCluster(baseCluster);

                mockMvc.perform(MockMvcRequestBuilders
                                .post("/api/clusters/{sourceId}/move-raspberry/{raspberryId}/to/{targetId}",
                                                baseCluster.getId(), testRaspberry.getId(), ecoCluster.getId())
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(ecoCluster.getId()))
                                .andExpect(jsonPath("$.rasperryIds[0]").value(testRaspberry.getId()));
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testMergeClusters() throws Exception {

                Userx admin = userService.getUserByUsername("admin");
                assertNotNull(admin, "Admin user should not be null");

                Net testNet = new Net();
                testNet.setName("Test Net");
                testNet = netService.saveNet(testNet);
                assertNotNull(testNet, "Test net should not be null");

                Playlist testPlaylist = new Playlist();
                testPlaylist.setName("Test Playlist");
                testPlaylist.setOwner(admin);
                testPlaylist = playlistService.savePlaylist(testPlaylist);
                assertNotNull(testPlaylist, "Test playlist should not be null");

                Cluster baseCluster = new Cluster();
                baseCluster.setName("Base Cluster");
                baseCluster.setNet(testNet);
                baseCluster.setDefaultPlaylist(testPlaylist);
                baseCluster = clusterService.saveCluster(baseCluster);
                assertNotNull(baseCluster, "Base cluster should not be null");

                EcoCluster ecoCluster = new EcoCluster();
                ecoCluster.setName("Eco Cluster");
                ecoCluster.setNet(testNet);
                ecoCluster.setDefaultPlaylist(testPlaylist);
                ecoCluster.setTimeoutDuration(45);
                ecoCluster = (EcoCluster) clusterService.saveCluster(ecoCluster);
                assertNotNull(ecoCluster, "Eco cluster should not be null");

                Raspberry testRaspberry = new Raspberry();
                testRaspberry.setWebAppLp(8080);
                testRaspberry.setCluster(baseCluster);
                testRaspberry.setAddress("127.0.0.1");
                testRaspberry = raspberryService.saveRaspberry(testRaspberry);
                assertNotNull(testRaspberry, "Test Raspberry should not be null");

                Raspberry secondRaspberry = new Raspberry();
                secondRaspberry.setWebAppLp(8081);
                secondRaspberry.setCluster(ecoCluster);
                secondRaspberry.setAddress("127.0.0.2");
                secondRaspberry = raspberryService.saveRaspberry(secondRaspberry);
                assertNotNull(secondRaspberry, "Second Raspberry should not be null");

                Set<Raspberry> baseRaspberries = new HashSet<>();
                baseRaspberries.add(testRaspberry);
                baseCluster.setRaspberries(baseRaspberries);
                clusterService.saveCluster(baseCluster);

                Set<Raspberry> ecoRaspberries = new HashSet<>();
                ecoRaspberries.add(secondRaspberry);
                ecoCluster.setRaspberries(ecoRaspberries);
                clusterService.saveCluster(ecoCluster);

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters/merge")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .param("sourceClusterId", ecoCluster.getId().toString())
                                .param("targetClusterId", baseCluster.getId().toString())
                                .param("useSourcePlaylist", "false")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(baseCluster.getId()));

                mockMvc.perform(MockMvcRequestBuilders.get("/api/clusters/{id}", ecoCluster.getId())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound());
        }

        @Test
        @WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
        void testSplitCluster() throws Exception {

                Userx admin = userService.getUserByUsername("admin");
                assertNotNull(admin, "Admin user should not be null");

                Net testNet = new Net();
                testNet.setName("Test Net");
                testNet = netService.saveNet(testNet);
                assertNotNull(testNet, "Test net should not be null");

                Playlist testPlaylist = new Playlist();
                testPlaylist.setName("Test Playlist");
                testPlaylist.setOwner(admin);
                testPlaylist = playlistService.savePlaylist(testPlaylist);
                assertNotNull(testPlaylist, "Test playlist should not be null");

                Cluster baseCluster = new Cluster();
                baseCluster.setName("Base Cluster");
                baseCluster.setNet(testNet);
                baseCluster.setDefaultPlaylist(testPlaylist);
                baseCluster = clusterService.saveCluster(baseCluster);
                assertNotNull(baseCluster, "Base cluster should not be null");

                Raspberry testRaspberry = new Raspberry();
                testRaspberry.setWebAppLp(8080);
                testRaspberry.setCluster(baseCluster);
                testRaspberry.setAddress("127.0.0.1");
                testRaspberry = raspberryService.saveRaspberry(testRaspberry);
                assertNotNull(testRaspberry, "Test Raspberry should not be null");

                Set<Raspberry> baseRaspberries = new HashSet<>();
                baseRaspberries.add(testRaspberry);
                baseCluster.setRaspberries(baseRaspberries);
                clusterService.saveCluster(baseCluster);

                ClusterBaseCreateDTO newClusterDTO = new ClusterBaseCreateDTO(
                                "Split Cluster", testNet.getId(), testPlaylist.getId());

                mockMvc.perform(MockMvcRequestBuilders.post("/api/clusters/split")
                                .with(SecurityMockMvcRequestPostProcessors.csrf())
                                .param("sourceClusterId", baseCluster.getId().toString())
                                .param("useSourcePlaylist", "true")
                                .param("raspberryIds", testRaspberry.getId().toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(newClusterDTO)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.name").value("Split Cluster"))
                                .andExpect(jsonPath("$.rasperryIds[0]").value(testRaspberry.getId()));
        }
}