package at.qe.skeleton.tests;



import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.PlaylistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link ClusterService}.
 */
/*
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

    @MockBean
    private PlaylistService playlistService;

    private Cluster testCluster;
    private Cluster secondCluster;
    private EcoCluster testEcoCluster;
    private TimedPlaybackCluster testTimedCluster;
    private Net testNet;
    private Playlist testPlaylist;
    private Playlist secondPlaylist;
    private Raspberry testRaspberry;
    private Raspberry secondRaspberry;

    @BeforeEach
    public void setupData() {

        netRepository.findAll().forEach(net -> netRepository.delete(net));
        raspberryRepository.findAll().forEach(raspberry -> raspberryRepository.delete(raspberry));
        clusterRepository.findAll().forEach(cluster -> clusterRepository.delete(cluster));
        playlistRepository.findAll().forEach(playlist -> playlistRepository.delete(playlist));

        // Create test net
        testNet = new Net();
        testNet.setName("testNet");
        netRepository.save(testNet);

        // Create test playlists
        String username = "admin"; // This matches the @WithMockUser annotation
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

        // Create test clusters
        testCluster = new Cluster();
        testCluster.setName("testCluster");
        testCluster.setNet(testNet);
        testCluster.setDefaultPlaylist(testPlaylist);
        clusterRepository.save(testCluster);

        secondCluster = new Cluster();
        secondCluster.setName("secondCluster");
        secondCluster.setNet(testNet);
        secondCluster.setDefaultPlaylist(testPlaylist);
        clusterRepository.save(secondCluster);

        // Create eco cluster
        testEcoCluster = new EcoCluster();
        testEcoCluster.setName("ecoCluster");
        testEcoCluster.setNet(testNet);
        testEcoCluster.setDefaultPlaylist(testPlaylist);
        testEcoCluster.setTimeoutDuration(30);
        clusterRepository.save(testEcoCluster);

        // Create timed cluster
        testTimedCluster = new TimedPlaybackCluster();
        testTimedCluster.setName("timedCluster");
        testTimedCluster.setNet(testNet);
        testTimedCluster.setDefaultPlaylist(testPlaylist);
        testTimedCluster.setTimedPlaylist(secondPlaylist);
        testTimedCluster.setStartTime(Timestamp.valueOf(LocalDateTime.of(LocalDate.now(), LocalTime.of(8, 0))));
        testTimedCluster.setEndTime(Timestamp.valueOf(LocalDateTime.of(LocalDate.now(), LocalTime.of(17, 0))));
        clusterRepository.save(testTimedCluster);

        // Create test raspberries
        testRaspberry = new Raspberry();
        testRaspberry.setCluster(testCluster);
        testRaspberry.setWebAppLp(8080);
        testRaspberry.setAddress("127.0.0.1");
        raspberryRepository.save(testRaspberry);

        secondRaspberry = new Raspberry();
        secondRaspberry.setCluster(testCluster);
        secondRaspberry.setWebAppLp(8081);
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
        Mockito.when(playlistService.getPlaylist(testPlaylist.getId())).thenReturn(Optional.of(testPlaylist));
        Mockito.when(playlistService.getPlaylist(secondPlaylist.getId())).thenReturn(Optional.of(secondPlaylist));
    }

    @Test
    public void testGetCluster() {
        Optional<Cluster> found = clusterService.getCluster(testCluster.getId());

        assertTrue(found.isPresent(), "Cluster should be found");
        assertEquals(testCluster.getId(), found.get().getId(), "Cluster ID should match");
        assertEquals(testCluster.getName(), found.get().getName(), "Cluster name should match");
        assertEquals(testCluster.getNet().getId(), found.get().getNet().getId(), "Net ID should match");

        // Test non-existent cluster
        Optional<Cluster> notFound = clusterService.getCluster(9999L);
        assertFalse(notFound.isPresent(), "Non-existent cluster should not be found");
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
            } else if (cluster.getId().equals(testEcoCluster.getId())) {
                foundEco = true;
                assertEquals(30, ((EcoCluster) cluster).getTimeoutDuration(),
                        "Eco cluster should have correct timeout");
            } else if (cluster.getId().equals(testTimedCluster.getId())) {
                foundTimed = true;
                assertEquals(8, ((TimedPlaybackCluster) cluster).getStartTime().toLocalDateTime().getHour(),
                        "Timed cluster should have correct start time hour");
                assertEquals(17, ((TimedPlaybackCluster) cluster).getEndTime().toLocalDateTime().getHour(),
                        "Timed cluster should have correct end time hour");
            }
        }

        assertTrue(foundBase, "Base cluster should be in the list");
        assertTrue(foundEco, "Eco cluster should be in the list");
        assertTrue(foundTimed, "Timed cluster should be in the list");
    }

    @Test
    public void testGetClustersByNet() {
        List<Cluster> clusters = clusterService.getClustersByNet(testNet.getId());

        assertFalse(clusters.isEmpty(), "Clusters list should not be empty");
        assertEquals(4, clusters.size(), "Should return exactly 4 clusters");
        assertTrue(clusters.stream().allMatch(c -> c.getNet().getId().equals(testNet.getId())),
                "All clusters should belong to the test net");

        // Test non-existent net
        assertThrows(EntityNotFoundException.class, () -> {
            clusterService.getClustersByNet(9999L);
        }, "Should throw EntityNotFoundException for non-existent net");
    }

    @Test
    public void testSaveCluster() {
        // Test creating a new base cluster
        Cluster newCluster = new Cluster();
        newCluster.setName("newCluster");
        newCluster.setNet(testNet);
        newCluster.setDefaultPlaylist(testPlaylist);

        Cluster savedCluster = clusterService.saveCluster(newCluster);

        assertNotNull(savedCluster.getId(), "Saved cluster should have an ID");
        assertEquals("newCluster", savedCluster.getName(), "Name should be saved correctly");

        // Verify it was saved to the database
        Optional<Cluster> fromDb = clusterRepository.findById(savedCluster.getId());
        assertTrue(fromDb.isPresent(), "Cluster should exist in database");

        // Test creating a new eco cluster
        EcoCluster newEcoCluster = new EcoCluster();
        newEcoCluster.setName("newEcoCluster");
        newEcoCluster.setNet(testNet);
        newEcoCluster.setDefaultPlaylist(testPlaylist);
        newEcoCluster.setTimeoutDuration(45);

        EcoCluster savedEcoCluster = (EcoCluster) clusterService.saveCluster(newEcoCluster);

        assertNotNull(savedEcoCluster.getId(), "Saved eco cluster should have an ID");
        assertEquals(45, savedEcoCluster.getTimeoutDuration(), "Timeout duration should be saved correctly");

        // Test creating a new timed cluster
        TimedPlaybackCluster newTimedCluster = new TimedPlaybackCluster();
        newTimedCluster.setName("newTimedCluster");
        newTimedCluster.setNet(testNet);
        newTimedCluster.setDefaultPlaylist(testPlaylist);
        newTimedCluster.setTimedPlaylist(secondPlaylist);
        newTimedCluster.setStartTime(Timestamp.valueOf(LocalDateTime.of(LocalDate.now(), LocalTime.of(9, 0))));
        newTimedCluster.setEndTime(Timestamp.valueOf(LocalDateTime.of(LocalDate.now(), LocalTime.of(18, 0))));
        TimedPlaybackCluster savedTimedCluster = (TimedPlaybackCluster) clusterService.saveCluster(newTimedCluster);

        assertNotNull(savedTimedCluster.getId(), "Saved timed cluster should have an ID");
        assertEquals(9, savedTimedCluster.getStartTime().toLocalDateTime().getHour(),
                "Start time hour should be saved correctly");
    }

    @Test
    public void testSaveClusterValidation() {
        // Test null name
        Cluster noName = new Cluster();
        noName.setNet(testNet);
        noName.setDefaultPlaylist(testPlaylist);

        assertThrows(InvalidEntityException.class, () -> {
            clusterService.saveCluster(noName);
        }, "Should throw InvalidEntityException for null name");

        // Test empty name
        Cluster emptyName = new Cluster();
        emptyName.setName("  ");
        emptyName.setNet(testNet);
        emptyName.setDefaultPlaylist(testPlaylist);

        assertThrows(InvalidEntityException.class, () -> {
            clusterService.saveCluster(emptyName);
        }, "Should throw InvalidEntityException for empty name");

        // Test null net
        Cluster noNet = new Cluster();
        noNet.setName("noNet");
        noNet.setDefaultPlaylist(testPlaylist);

        assertThrows(InvalidEntityException.class, () -> {
            clusterService.saveCluster(noNet);
        }, "Should throw InvalidEntityException for null net");

        // Test null playlist
        Cluster noPlaylist = new Cluster();
        noPlaylist.setName("noPlaylist");
        noPlaylist.setNet(testNet);

        assertThrows(InvalidEntityException.class, () -> {
            clusterService.saveCluster(noPlaylist);
        }, "Should throw InvalidEntityException for null playlist");

        // Test non-existent net
        Net nonExistentNet = new Net();
        nonExistentNet.setId(9999L);

        Cluster withNonExistentNet = new Cluster();
        withNonExistentNet.setName("withNonExistentNet");
        withNonExistentNet.setNet(nonExistentNet);
        withNonExistentNet.setDefaultPlaylist(testPlaylist);

        assertThrows(InvalidEntityException.class, () -> {
            clusterService.saveCluster(withNonExistentNet);
        }, "Should throw InvalidEntityException for non-existent net");

        // Test non-existent playlist
        Playlist nonExistentPlaylist = new Playlist();
        nonExistentPlaylist.setId(9999L);

        Cluster withNonExistentPlaylist = new Cluster();
        withNonExistentPlaylist.setName("withNonExistentPlaylist");
        withNonExistentPlaylist.setNet(testNet);
        withNonExistentPlaylist.setDefaultPlaylist(nonExistentPlaylist);

        assertThrows(InvalidEntityException.class, () -> {
            clusterService.saveCluster(withNonExistentPlaylist);
        }, "Should throw InvalidEntityException for non-existent playlist");
    }

    @Test
    public void testUpdateCluster() {
        // Test updating a base cluster
        Cluster clusterToUpdate = clusterRepository.findById(testCluster.getId()).orElseThrow();
        clusterToUpdate.setName("updatedName");

        Cluster updatedCluster = clusterService.updateCluster(testCluster.getId(), clusterToUpdate);

        assertEquals("updatedName", updatedCluster.getName(), "Name should be updated");

        // Test updating an eco cluster
        EcoCluster ecoClusterToUpdate = (EcoCluster) clusterRepository.findById(testEcoCluster.getId()).orElseThrow();
        ecoClusterToUpdate.setName("updatedEcoName");
        ecoClusterToUpdate.setTimeoutDuration(60);

        EcoCluster updatedEcoCluster = (EcoCluster) clusterService.updateCluster(testEcoCluster.getId(),
                ecoClusterToUpdate);

        assertEquals("updatedEcoName", updatedEcoCluster.getName(), "Name should be updated");
        assertEquals(60, updatedEcoCluster.getTimeoutDuration(), "Timeout duration should be updated");

        // Test updating a timed cluster
        TimedPlaybackCluster timedClusterToUpdate = (TimedPlaybackCluster) clusterRepository
                .findById(testTimedCluster.getId())
                .orElseThrow();
        timedClusterToUpdate.setName("updatedTimedName");
        timedClusterToUpdate.setStartTime(Timestamp.valueOf(LocalDateTime.of(LocalDate.now(), LocalTime.of(10, 0))));
        timedClusterToUpdate.setEndTime(Timestamp.valueOf(LocalDateTime.of(LocalDate.now(), LocalTime.of(19, 0))));

        TimedPlaybackCluster updatedTimedCluster = (TimedPlaybackCluster) clusterService.updateCluster(
                testTimedCluster.getId(),
                timedClusterToUpdate);

        assertEquals("updatedTimedName", updatedTimedCluster.getName(), "Name should be updated");
        assertEquals(10, updatedTimedCluster.getStartTime().toLocalDateTime().getHour(),
                "Start time hour should be updated");
        assertEquals(19, updatedTimedCluster.getEndTime().toLocalDateTime().getHour(),
                "End time hour should be updated");

        // Test non-existent cluster
        assertThrows(EntityNotFoundException.class, () -> {
            clusterService.updateCluster(9999L, new Cluster());
        }, "Should throw EntityNotFoundException for non-existent cluster");

        // Test changing cluster type
        assertThrows(InvalidEntityException.class, () -> {
            EcoCluster convertToEco = new EcoCluster();
            convertToEco.setName("convertedToEco");
            convertToEco.setNet(testNet);
            convertToEco.setDefaultPlaylist(testPlaylist);
            convertToEco.setTimeoutDuration(30);

            clusterService.updateCluster(testCluster.getId(), convertToEco);
        }, "Should throw InvalidEntityException when trying to change cluster type");
    }

    @Test
    public void testDeleteCluster() {
        Long clusterId = testCluster.getId();

        clusterService.deleteCluster(clusterId);

        Optional<Cluster> deleted = clusterRepository.findById(clusterId);
        assertFalse(deleted.isPresent(), "Cluster should be deleted");

        // Test non-existent cluster
        assertThrows(InvalidEntityException.class, () -> {
            clusterService.deleteCluster(9999L);
        }, "Should throw InvalidEntityException for non-existent cluster");
    }

    @Test
    public void testMoveRaspberry() {
        Cluster sourceCluster = testCluster;
        Cluster targetCluster = secondCluster;
        Long raspberryId = testRaspberry.getId();

        // Make sure raspberries are set correctly before the test
        assertTrue(sourceCluster.getRaspberries().stream().anyMatch(r -> r.getId().equals(raspberryId)),
                "Raspberry should be in source cluster before moving");

        if (targetCluster.getRaspberries() == null) {
            targetCluster.setRaspberries(new HashSet<>());
            clusterRepository.save(targetCluster);
        }

        assertFalse(targetCluster.getRaspberries().stream().anyMatch(r -> r.getId().equals(raspberryId)),
                "Raspberry should not be in target cluster before moving");

        // Move raspberry
        Cluster updatedTargetCluster = clusterService.moveRaspberry(
                sourceCluster.getId(), targetCluster.getId(), raspberryId);

        // Refresh clusters from database
        Cluster refreshedSourceCluster = clusterRepository.findById(sourceCluster.getId()).orElseThrow();
        Cluster refreshedTargetCluster = clusterRepository.findById(targetCluster.getId()).orElseThrow();

        // Verify raspberry was moved
        assertFalse(refreshedSourceCluster.getRaspberries().stream().anyMatch(r -> r.getId().equals(raspberryId)),
                "Raspberry should no longer be in source cluster");

        assertTrue(refreshedTargetCluster.getRaspberries().stream().anyMatch(r -> r.getId().equals(raspberryId)),
                "Raspberry should now be in target cluster");

        // Test with non-existent source cluster
        assertThrows(EntityNotFoundException.class, () -> {
            clusterService.moveRaspberry(9999L, targetCluster.getId(), raspberryId);
        }, "Should throw EntityNotFoundException for non-existent source cluster");

        // Test with non-existent target cluster
        assertThrows(EntityNotFoundException.class, () -> {
            clusterService.moveRaspberry(sourceCluster.getId(), 9999L, raspberryId);
        }, "Should throw EntityNotFoundException for non-existent target cluster");

        // Test with non-existent raspberry
        assertThrows(EntityNotFoundException.class, () -> {
            clusterService.moveRaspberry(sourceCluster.getId(), targetCluster.getId(), 9999L);
        }, "Should throw EntityNotFoundException for non-existent raspberry");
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
        Optional<Cluster> deletedSource = clusterRepository.findById(sourceCluster.getId());
        assertFalse(deletedSource.isPresent(), "Source cluster should be deleted");

        // Verify target cluster has source playlist and all raspberries
        assertEquals(sourceCluster.getDefaultPlaylist().getId(), mergedCluster.getDefaultPlaylist().getId(),
                "Target cluster should have source playlist");

        assertEquals(initialTargetRaspberryCount + sourceRaspberryCount, mergedCluster.getRaspberries().size(),
                "Target cluster should have all raspberries from both clusters");

        // Setup for testing keep target playlist
        Cluster newSourceCluster = new Cluster();
        newSourceCluster.setName("newSourceCluster");
        newSourceCluster.setNet(testNet);
        newSourceCluster.setDefaultPlaylist(secondPlaylist);
        newSourceCluster.setRaspberries(new HashSet<>());
        clusterRepository.save(newSourceCluster);

        Raspberry newRaspberry = new Raspberry();
        newRaspberry.setCluster(newSourceCluster);
        newRaspberry.setWebAppLp(8082);
        newRaspberry.setAddress("128.0.0.1");
        raspberryRepository.save(newRaspberry);

        newSourceCluster.getRaspberries().add(newRaspberry);
        clusterRepository.save(newSourceCluster);

        // Create a fresh target cluster
        Cluster freshTargetCluster = new Cluster();
        freshTargetCluster.setName("freshTargetCluster");
        freshTargetCluster.setNet(testNet);
        freshTargetCluster.setDefaultPlaylist(testPlaylist);
        freshTargetCluster.setRaspberries(new HashSet<>());
        clusterRepository.save(freshTargetCluster);

        // Test merging with target playlist
        Cluster mergedWithTargetPlaylist = clusterService.mergeClusters(
                newSourceCluster.getId(), freshTargetCluster.getId(), false);

        assertEquals(testPlaylist.getId(), mergedWithTargetPlaylist.getDefaultPlaylist().getId(),
                "Target cluster should keep its playlist");

        // Test merging clusters from different nets
        Net secondNet = new Net();
        secondNet.setName("secondNet");
        netRepository.save(secondNet);

        Cluster differentNetCluster = new Cluster();
        differentNetCluster.setName("differentNetCluster");
        differentNetCluster.setNet(secondNet);
        differentNetCluster.setDefaultPlaylist(testPlaylist);
        clusterRepository.save(differentNetCluster);

        assertThrows(InvalidEntityException.class, () -> {
            clusterService.mergeClusters(differentNetCluster.getId(), freshTargetCluster.getId(), false);
        }, "Should throw InvalidEntityException when merging clusters from different nets");
    }

    @Test
    public void testSplitCluster() {
        Cluster sourceCluster = testCluster;
        String newClusterName = "splitCluster";

        // Ensure source cluster has raspberries
        assertFalse(sourceCluster.getRaspberries().isEmpty(), "Source cluster should have raspberries");

        // Select one raspberry to move
        Raspberry raspberryToMove = sourceCluster.getRaspberries().iterator().next();
        Set<Long> raspberryIds = Set.of(raspberryToMove.getId());

        // Test splitting with source playlist
        Cluster newCluster = clusterService.splitCluster(
                sourceCluster.getId(), newClusterName, raspberryIds, true, null);

        // Verify new cluster was created correctly
        assertNotNull(newCluster.getId(), "New cluster should have an ID");
        assertEquals(newClusterName, newCluster.getName(), "New cluster should have correct name");
        assertEquals(sourceCluster.getDefaultPlaylist().getId(), newCluster.getDefaultPlaylist().getId(),
                "New cluster should have source playlist");
        assertEquals(1, newCluster.getRaspberries().size(), "New cluster should have one raspberry");
        assertTrue(newCluster.getRaspberries().stream().anyMatch(r -> r.getId().equals(raspberryToMove.getId())),
                "New cluster should contain the specified raspberry");

        // Verify raspberry was removed from source cluster
        Cluster refreshedSourceCluster = clusterRepository.findById(sourceCluster.getId()).orElseThrow();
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

        // Test splitting with empty raspberry IDs
        assertThrows(InvalidEntityException.class, () -> {
            clusterService.splitCluster(sourceCluster.getId(), "emptySplitCluster", Collections.emptySet(), true, null);
        }, "Should throw InvalidEntityException when splitting with empty raspberry IDs");

        // Test splitting with non-existent raspberry IDs
        assertThrows(InvalidEntityException.class, () -> {
            clusterService.splitCluster(sourceCluster.getId(), "nonExistentRaspberrySplit", Set.of(9999L), true, null);
        }, "Should throw InvalidEntityException when splitting with non-existent raspberry IDs");

        // Test non-existent source cluster
        assertThrows(EntityNotFoundException.class, () -> {
            clusterService.splitCluster(9999L, "nonExistentClusterSplit", Set.of(raspberryToMove.getId()), true, null);
        }, "Should throw EntityNotFoundException for non-existent source cluster");

        // Test splitting without specifying playlist source
        assertThrows(InvalidEntityException.class, () -> {
            clusterService.splitCluster(sourceCluster.getId(), "noPlaylistSplit", Set.of(raspberryToMove.getId()),
                    false, null);
        }, "Should throw InvalidEntityException when not specifying playlist source");
    }

    @Test
    @WithMockUser(username = "user", authorities = { "NET_USER" })
    public void testUnauthorizedAccess() {
        assertThrows(AccessDeniedException.class, () -> clusterService.getAllClusters(),
                "NET_USER should not be able to get all clusters");

        assertThrows(AccessDeniedException.class, () -> clusterService.getCluster(testCluster.getId()),
                "NET_USER should not be able to get cluster by ID");

        assertThrows(AccessDeniedException.class, () -> clusterService.saveCluster(testCluster),
                "NET_USER should not be able to save cluster");

        assertThrows(AccessDeniedException.class, () -> clusterService.deleteCluster(testCluster.getId()),
                "NET_USER should not be able to delete cluster");
    }
}
*/