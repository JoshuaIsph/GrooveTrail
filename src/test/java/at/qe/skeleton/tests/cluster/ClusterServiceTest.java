package at.qe.skeleton.tests.cluster;

import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.ModeConfigService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.TimedPlaybackService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link ClusterService}.
 */

@SpringBootTest
@Transactional
@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
public class ClusterServiceTest {

        @Autowired
        private ClusterService clusterService;

        @Autowired
        private ClusterRepository clusterRepository;

        @Autowired
        private NetRepository netRepository;

        @Autowired
        private PlaylistRepository playlistRepository;

        @Autowired
        private RaspberryRepository raspberryRepository;

        @Autowired
        private UserxRepository userxRepository;

        @Autowired
        private ModeConfigService modeConfigService;

        @Autowired
        private TimedPlaybackRepository timedPlaybackRepository;

        @MockBean
        private PlaylistService playlistService;

        @PersistenceContext
        private EntityManager entityManager;

        private Cluster testCluster;
        private Cluster secondCluster;
        private Cluster ecoCluster;
        private Cluster timedCluster;
        private Net testNet;
        private Playlist testPlaylist;
        private Playlist secondPlaylist;
        private Raspberry testRaspberry;
        private Raspberry secondRaspberry;
        private ModeConfig baseConfig;
        private ModeConfig ecoConfig;
        private ModeConfig timedConfig;
        private TimedPlayback timedPlayback;

        private void clearTables() {
                // Use native queries to delete data in the correct order
                entityManager.createNativeQuery("DELETE FROM sensor_station").executeUpdate();
                entityManager.createNativeQuery("DELETE FROM raspberry").executeUpdate();
                entityManager.createNativeQuery("DELETE FROM mode_config_assigned_timed_playbacks").executeUpdate();
                entityManager.createNativeQuery("DELETE FROM timed_playback").executeUpdate();
                entityManager.createNativeQuery("DELETE FROM cluster").executeUpdate();
                entityManager.createNativeQuery("DELETE FROM net WHERE name = 'testNet'").executeUpdate();
                entityManager.createNativeQuery(
                                "DELETE FROM playlist WHERE name = 'testPlaylist' OR name = 'secondPlaylist'")
                                .executeUpdate();
                // Delete mode configs that aren't referenced anymore
                entityManager.createNativeQuery(
                                "DELETE FROM mode_config WHERE id NOT IN (SELECT mode_config_id FROM cluster WHERE mode_config_id IS NOT NULL) AND id NOT IN (SELECT mode_config_id FROM net WHERE mode_config_id IS NOT NULL) AND id NOT IN (SELECT mode_config_id FROM room WHERE mode_config_id IS NOT NULL) AND id NOT IN (SELECT parent_id FROM mode_config WHERE parent_id IS NOT NULL)")
                                .executeUpdate();
        }

        @BeforeEach
        public void setupData() {
                clearTables(); // required because the SQL dump woud infere with the unit tests here
                String username = "admin";
                Optional<Userx> userOptional = userxRepository.findFirstByUsername(username);
                Userx user = userOptional.orElseThrow(() -> new RuntimeException("Test user 'admin' not found"));

                testPlaylist = new Playlist();
                testPlaylist.setName("testPlaylist");
                testPlaylist.setOwner(user);
                playlistRepository.save(testPlaylist);

                secondPlaylist = new Playlist();
                secondPlaylist.setName("secondPlaylist");
                secondPlaylist.setOwner(user);
                playlistRepository.save(secondPlaylist);

                // Create test net (after playlists so we can set defaultPlaylist)
                testNet = new Net();
                testNet.setName("testNet");
                testNet.setDefaultPlaylist(testPlaylist);
                testNet.setIsPlaying(false);
                testNet.setModeConfig(new ModeConfig());
                netRepository.save(testNet);

                // Create a timed playback
                timedPlayback = new TimedPlayback();
                timedPlayback.setNet(testNet);
                timedPlayback.setName("testTimedPlayback");
                timedPlayback.setStartTime(LocalTime.of(8, 0));
                timedPlayback.setEndTime(LocalTime.of(17, 0));
                timedPlayback.setPlaylist(secondPlaylist);
                timedPlaybackRepository.save(timedPlayback);

                // Create ModeConfigs - create separate instances for each cluster
                baseConfig = new ModeConfig();
                baseConfig.setEco(false);
                baseConfig.setNightMode(false);
                baseConfig.setAssignedTimedPlaybacks(new ArrayList<>());
                modeConfigService.saveModeConfig(baseConfig);

                // Create a second base config for the second cluster
                ModeConfig secondBaseConfig = new ModeConfig();
                secondBaseConfig.setEco(false);
                secondBaseConfig.setNightMode(false);
                secondBaseConfig.setAssignedTimedPlaybacks(new ArrayList<>());
                modeConfigService.saveModeConfig(secondBaseConfig);

                ecoConfig = new ModeConfig();
                ecoConfig.setEco(true);
                ecoConfig.setEcoTimeout(30);
                ecoConfig.setAssignedTimedPlaybacks(new ArrayList<>());
                modeConfigService.saveModeConfig(ecoConfig);

                timedConfig = new ModeConfig();
                timedConfig.setAssignedTimedPlaybacks(List.of(timedPlayback));
                modeConfigService.saveModeConfig(timedConfig);

                // Create test clusters
                testCluster = new Cluster();
                testCluster.setName("testCluster");
                testCluster.setNet(testNet);
                testCluster.setDefaultPlaylist(testPlaylist);
                testCluster.setModeConfig(baseConfig);
                testCluster.setIsPlaying(false);
                clusterRepository.save(testCluster); // Save only once

                secondCluster = new Cluster();
                secondCluster.setName("secondCluster");
                secondCluster.setNet(testNet);
                secondCluster.setDefaultPlaylist(testPlaylist);
                secondCluster.setIsPlaying(false);
                secondCluster.setModeConfig(secondBaseConfig); // Use the second base config
                clusterRepository.save(secondCluster);

                ecoCluster = new Cluster();
                ecoCluster.setName("ecoCluster");
                ecoCluster.setNet(testNet);
                ecoCluster.setDefaultPlaylist(testPlaylist);
                ecoCluster.setModeConfig(ecoConfig);
                ecoCluster.setIsPlaying(false);
                clusterRepository.save(ecoCluster);

                timedCluster = new Cluster();
                timedCluster.setName("timedCluster");
                timedCluster.setNet(testNet);
                timedCluster.setDefaultPlaylist(testPlaylist);
                timedCluster.setModeConfig(timedConfig);
                ecoCluster.setIsPlaying(false);
                clusterRepository.save(timedCluster);

                // Create test raspberries
                testRaspberry = new Raspberry();
                testRaspberry.setCluster(testCluster);
                testRaspberry.setAddress("127.0.0.1");
                raspberryRepository.save(testRaspberry);

                secondRaspberry = new Raspberry();
                secondRaspberry.setCluster(testCluster);
                secondRaspberry.setAddress("127.0.0.2");
                raspberryRepository.save(secondRaspberry);

                // Setup cluster's raspberries collection
                if (testCluster.getRaspberries() == null) {
                        testCluster.setRaspberries(new HashSet<>());
                }
                testCluster.getRaspberries().add(testRaspberry);
                testCluster.getRaspberries().add(secondRaspberry);
                clusterRepository.save(testCluster);

                // Setup mock playlist service behavior
                Mockito.when(playlistService.getPlaylist(testPlaylist.getId())).thenReturn(testPlaylist);
                Mockito.when(playlistService.getPlaylist(secondPlaylist.getId()))
                                .thenReturn(secondPlaylist);
        }

        @Test
        public void testGetCluster() {
                Cluster found = clusterService.getCluster(testCluster.getId());

                assertNotNull(found, "Cluster should be found");
                assertEquals(testCluster.getId(), found.getId(), "Cluster ID should match");
                assertEquals(testCluster.getName(), found.getName(), "Cluster name should match");
                assertEquals(testCluster.getNet().getId(), found.getNet().getId(), "Net ID should match");

                // Test non-existent cluster
                assertThrows(EntityNotFoundException.class, () -> {
                        clusterService.getCluster(9999L);
                }, "Should throw EntityNotFoundException for non-existent cluster");
        }

        @Test
        public void testGetAllClusters() {
                List<Cluster> clusters = clusterService.getAllClusters();

                assertFalse(clusters.isEmpty(), "Clusters list should not be empty");
                assertTrue(clusters.size() >= 4, "Should return at least 4 clusters");

                boolean foundBase = false;
                boolean foundEco = false;
                boolean foundTimed = false;

                for (Cluster cluster : clusters) {
                        if (cluster.getId().equals(testCluster.getId())) {
                                foundBase = true;
                                assertFalse(cluster.getModeConfig().isEco(), "Base cluster should not be in eco mode");
                        } else if (cluster.getId().equals(ecoCluster.getId())) {
                                foundEco = true;
                                assertTrue(cluster.getModeConfig().isEco(), "Eco cluster should be in eco mode");
                                assertEquals(30, cluster.getModeConfig().getEcoTimeout(),
                                                "Eco cluster should have correct timeout");
                        } else if (cluster.getId().equals(timedCluster.getId())) {
                                foundTimed = true;
                                assertFalse(cluster.getModeConfig().getAssignedTimedPlaybacks().isEmpty(),
                                                "Timed cluster should have assigned timed playbacks");
                                assertEquals(timedPlayback.getId(),
                                                cluster.getModeConfig().getAssignedTimedPlaybacks().get(0).getId(),
                                                "Timed cluster should have correct timed playback");
                        }
                }

                assertTrue(foundBase, "Base cluster should be in the list");
                assertTrue(foundEco, "Eco cluster should be in the list");
                assertTrue(foundTimed, "Timed cluster should be in the list");
        }

        @Test
        public void testSaveCluster() {

                Cluster savedCluster = secondCluster;

                assertNotNull(savedCluster.getId(), "Saved cluster should have an ID");
                assertEquals("secondCluster", savedCluster.getName(), "Name should be saved correctly");

                // Verify it was saved to the database
                Cluster fromDb = clusterService.getCluster(savedCluster.getId());
                assertNotNull(fromDb, "Cluster should exist in database");

                // Test creating a cluster with eco mode
                ModeConfig newEcoConfig = new ModeConfig();
                newEcoConfig.setEco(true);
                newEcoConfig.setEcoTimeout(45);
                modeConfigService.saveModeConfig(newEcoConfig);

                Cluster newEcoCluster = new Cluster();
                newEcoCluster.setName("newEcoCluster");
                newEcoCluster.setNet(testNet);
                newEcoCluster.setDefaultPlaylist(testPlaylist);
                newEcoCluster.setModeConfig(newEcoConfig);

                Cluster savedEcoCluster = clusterService.saveCluster(newEcoCluster);

                assertNotNull(savedEcoCluster.getId(), "Saved eco cluster should have an ID");
                assertTrue(savedEcoCluster.getModeConfig().isEco(), "Saved cluster should be in eco mode");
                assertEquals(45, savedEcoCluster.getModeConfig().getEcoTimeout(),
                                "Timeout duration should be saved correctly");

                // Test creating a cluster with timed playback
                TimedPlayback newTimedPlayback = new TimedPlayback();
                newTimedPlayback.setName("newTimedPlayback");
                newTimedPlayback.setNet(testNet);
                newTimedPlayback.setStartTime(LocalTime.of(9, 0));
                newTimedPlayback.setEndTime(LocalTime.of(18, 0));
                newTimedPlayback.setPlaylist(secondPlaylist);
                timedPlaybackRepository.save(newTimedPlayback);

                ModeConfig newTimedConfig = new ModeConfig();
                newTimedConfig.setAssignedTimedPlaybacks(List.of(newTimedPlayback));
                modeConfigService.saveModeConfig(newTimedConfig);

                Cluster newTimedCluster = new Cluster();
                newTimedCluster.setName("newTimedCluster");
                newTimedCluster.setNet(testNet);
                newTimedCluster.setDefaultPlaylist(testPlaylist);
                newTimedCluster.setModeConfig(newTimedConfig);

                Cluster savedTimedCluster = clusterService.saveCluster(newTimedCluster);

                assertNotNull(savedTimedCluster.getId(), "Saved timed cluster should have an ID");
                assertFalse(savedTimedCluster.getModeConfig().getAssignedTimedPlaybacks().isEmpty(),
                                "Saved cluster should have assigned timed playbacks");
                assertEquals(newTimedPlayback.getId(),
                                savedTimedCluster.getModeConfig().getAssignedTimedPlaybacks().get(0).getId(),
                                "Timed playback should be saved correctly");
        }

        @Test
        public void testUpdateModeConfig() {
                // Test updating a cluster's mode config
                ModeConfig updatedEcoConfig = new ModeConfig();
                updatedEcoConfig.setEco(true);
                updatedEcoConfig.setEcoTimeout(60);
                updatedEcoConfig.setAssignedTimedPlaybacks(new ArrayList<>()); // Initialize with empty list
                modeConfigService.saveModeConfig(updatedEcoConfig);

                Cluster updatedCluster = clusterService.updateModeConfig(testCluster.getId(), updatedEcoConfig);

                assertTrue(updatedCluster.getModeConfig().isEco(), "Cluster should now be in eco mode");
                assertEquals(60, updatedCluster.getModeConfig().getEcoTimeout(), "Eco timeout should be updated");

                // Test updating to a timed playback config
                ModeConfig updatedTimedConfig = new ModeConfig();
                updatedTimedConfig.setAssignedTimedPlaybacks(List.of(timedPlayback));
                // Make sure other fields are initialized to avoid NPEs
                updatedTimedConfig.setEco(false);
                updatedTimedConfig.setNightMode(false);
                modeConfigService.saveModeConfig(updatedTimedConfig);

                Cluster updatedTimedCluster = clusterService.updateModeConfig(testCluster.getId(), updatedTimedConfig);

                assertFalse(updatedTimedCluster.getModeConfig().getAssignedTimedPlaybacks().isEmpty(),
                                "Cluster should now have assigned timed playbacks");
                assertEquals(timedPlayback.getId(),
                                updatedTimedCluster.getModeConfig().getAssignedTimedPlaybacks().get(0).getId(),
                                "Timed playback should be correctly assigned");
        }

        @Test
        public void testMergeClusters() {
                Cluster sourceCluster = testCluster;
                Cluster targetCluster = secondCluster;

                // Ensure source cluster has raspberries
                assertFalse(sourceCluster.getRaspberries().isEmpty(), "Source cluster should have raspberries");

                // Initialize target cluster raspberries if null
                if (targetCluster.getRaspberries() == null) {
                        targetCluster.setRaspberries(new HashSet<>());
                        clusterRepository.save(targetCluster);
                }

                int initialTargetRaspberryCount = targetCluster.getRaspberries().size();
                int sourceRaspberryCount = sourceCluster.getRaspberries().size();

                // Test merging with source playlist
                Cluster mergedCluster = clusterService.mergeClusters(
                                sourceCluster.getId(), targetCluster.getId(), true);

                // Verify source cluster was deleted
                assertThrows(EntityNotFoundException.class, () -> {
                        clusterService.getCluster(sourceCluster.getId());
                }, "Source cluster should be deleted");

                Net secondNet = new Net();
                secondNet.setName("secondNet");
                // Set required defaultPlaylist for secondNet
                secondNet.setDefaultPlaylist(testPlaylist);
                secondNet.setIsPlaying(false);
                secondNet.setModeConfig(new ModeConfig());
                netRepository.save(secondNet);

                assertEquals(initialTargetRaspberryCount + sourceRaspberryCount, mergedCluster.getRaspberries().size(),
                                "Target cluster should have all raspberries from both clusters");

                // Create a separate ModeConfig for differentNetCluster to avoid constraint
                // violation
                ModeConfig differentConfig = new ModeConfig();
                differentConfig.setEco(false);
                differentConfig.setNightMode(false);
                differentConfig.setAssignedTimedPlaybacks(new ArrayList<>());
                modeConfigService.saveModeConfig(differentConfig);

                Cluster differentNetCluster = new Cluster();
                differentNetCluster.setName("differentNetCluster");
                differentNetCluster.setNet(secondNet);
                differentNetCluster.setDefaultPlaylist(testPlaylist);
                differentNetCluster.setIsPlaying(false);
                differentNetCluster.setModeConfig(differentConfig); // Use new config instead of baseConfig
                clusterRepository.save(differentNetCluster);

                assertThrows(InvalidEntityException.class, () -> {
                        clusterService.mergeClusters(differentNetCluster.getId(), targetCluster.getId(), false);
                }, "Should throw InvalidEntityException when merging clusters from different nets");
        }

        @Test
        public void testSplitCluster() {
                // Ensure test cluster has raspberries
                assertFalse(testCluster.getRaspberries().isEmpty(), "Source cluster should have raspberries");

                // Select one raspberry to move
                Raspberry raspberryToMove = testCluster.getRaspberries().iterator().next();
                Set<Long> raspberryIds = Set.of(raspberryToMove.getId());

                // Test splitting with source playlist
                Cluster newCluster = clusterService.splitCluster(
                                testCluster.getId(), "splitCluster", raspberryIds, true, null);

                // Verify new cluster was created correctly
                assertNotNull(newCluster.getId(), "New cluster should have an ID");
                assertEquals("splitCluster", newCluster.getName(), "New cluster should have correct name");
                assertEquals(testCluster.getDefaultPlaylist().getId(), newCluster.getDefaultPlaylist().getId(),
                                "New cluster should have source playlist");
                assertEquals(1, newCluster.getRaspberries().size(), "New cluster should have one raspberry");
                assertTrue(newCluster.getRaspberries().stream()
                                .anyMatch(r -> r.getId().equals(raspberryToMove.getId())),
                                "New cluster should contain the specified raspberry");

                // Verify raspberry was removed from source cluster
                Cluster refreshedSourceCluster = clusterService.getCluster(testCluster.getId());
                assertFalse(
                                refreshedSourceCluster.getRaspberries().stream()
                                                .anyMatch(r -> r.getId().equals(raspberryToMove.getId())),
                                "Source cluster should no longer contain the moved raspberry");

                // Test splitting with specified playlist
                Raspberry remainingRaspberry = refreshedSourceCluster.getRaspberries().iterator().next();
                Set<Long> remainingRaspberryIds = Set.of(remainingRaspberry.getId());

                Cluster splitWithSpecifiedPlaylist = clusterService.splitCluster(
                                refreshedSourceCluster.getId(), "secondSplitCluster", remainingRaspberryIds, false,
                                secondPlaylist.getId());

                assertEquals(secondPlaylist.getId(), splitWithSpecifiedPlaylist.getDefaultPlaylist().getId(),
                                "New cluster should have specified playlist");

                // Test error cases
                assertThrows(InvalidEntityException.class, () -> {
                        clusterService.splitCluster(refreshedSourceCluster.getId(), "emptySplitCluster",
                                        Collections.emptySet(), true, null);
                }, "Should throw InvalidEntityException when splitting with empty raspberry IDs");

                assertThrows(InvalidEntityException.class, () -> {
                        clusterService.splitCluster(refreshedSourceCluster.getId(), "noPlaylistSplit",
                                        Set.of(raspberryToMove.getId()), false, null);
                }, "Should throw InvalidEntityException when not specifying playlist source");
        }

        @Test
        @WithMockUser(username = "user", authorities = { "NET_USER" })
        public void testUnauthorizedAccess() {
                assertThrows(AccessDeniedException.class, () -> clusterService.saveCluster(testCluster),
                                "NET_USER should not be able to save cluster");

                assertThrows(AccessDeniedException.class, () -> clusterService.deleteCluster(testCluster.getId()),
                                "NET_USER should not be able to delete cluster");
        }
}