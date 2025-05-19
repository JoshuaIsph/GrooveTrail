package at.qe.skeleton.tests;

import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.RaspberryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link RaspberryService}.
 */
@SpringBootTest
@Transactional
@WithMockUser(username = "user1", authorities = { "NET_USER" })
public class RaspberryServiceTest {

	@Autowired
	private RaspberryService raspberryService;

	@Autowired
	private RaspberryRepository raspberryRepository;

	@MockBean
	private ClusterService clusterService;

	@MockBean
	private RestTemplate restTemplate;

	@Autowired
	private PlaylistRepository playlistRepository;

	@Autowired
	private ClusterRepository clusterRepository;

	@Autowired
	private NetRepository netRepository;

	@Autowired
	private UserxRepository userxRepository;

	@Autowired
	private PlaylistService playlistService;

	private Raspberry testRaspberry;
	private Cluster testCluster;
	private Playlist testPlaylist;
	private Raspberry secondRaspberry;
	private Cluster secondCluster;
	private Raspberry thirdRaspberry;

	Playlist createPlaylist(String name, String description, State state) {
		Playlist playlist = new Playlist();
		playlist.setName(name);
		playlist.setDescription(description);
		playlist.setState(state);
		return playlistService.savePlaylist(playlist);
	}

	@BeforeEach
	public void setupData() {

		netRepository.findAll().forEach(net -> netRepository.delete(net));
		raspberryRepository.findAll().forEach(raspberry -> raspberryRepository.delete(raspberry));
		clusterRepository.findAll().forEach(cluster -> clusterRepository.delete(cluster));
		playlistRepository.findAll().forEach(playlist -> playlistRepository.delete(playlist));

		// Create test net
		Net net = new Net();
		net.setName("testNet");
		net.setDefaultPlaylist(createPlaylist("testPlaylist", "desc", State.PUBLIC));
		netRepository.save(net);

		String username = "user1"; // This matches the @WithMockUser annotation
		Optional<Userx> userOptional = userxRepository.findFirstByUsername(username);

		testPlaylist = new Playlist();
		if (userOptional.isPresent()) {
			Userx user = userOptional.get();

			testPlaylist.setName("testPlaylist");
			testPlaylist.setOwner(user); // Now passing the actual Userx object
			playlistRepository.save(testPlaylist);
		} else {
			// Handle the case where the user doesn't exist
			throw new RuntimeException(
					"Test user 'user1' not found in database. Make sure this user exists before running tests.");
		}

		// Create test cluster
		testCluster = new Cluster();
		testCluster.setName("testCluster");
		testCluster.setNet(net);
		testCluster.setDefaultPlaylist(testPlaylist);
		clusterRepository.save(testCluster);

		// Create test raspberry
		testRaspberry = new Raspberry();
		testRaspberry.setCluster(testCluster);
		testRaspberry.setWebAppLp(8080);
        testRaspberry.setAddress("127.0.0.1");
		raspberryRepository.save(testRaspberry);

		// Create a second raspberry in the same cluster
		secondRaspberry = new Raspberry();
		secondRaspberry.setCluster(testCluster);
		secondRaspberry.setWebAppLp(8081);
        secondRaspberry.setAddress("127.0.0.2");
		raspberryRepository.save(secondRaspberry);


		// Create a second cluster with its own raspberry
		secondCluster = new Cluster();
		secondCluster.setName("secondCluster");
		secondCluster.setNet(testCluster.getNet());
		secondCluster.setDefaultPlaylist(testPlaylist); // Use the same playlist
		clusterRepository.save(secondCluster);

		thirdRaspberry = new Raspberry();
		thirdRaspberry.setCluster(secondCluster);
		thirdRaspberry.setWebAppLp(9090);
        thirdRaspberry.setAddress("127.0.0.3");
		raspberryRepository.save(thirdRaspberry);

		// Setup mock cluster service behavior
		Mockito.when(clusterService.getCluster(testCluster.getId())).thenReturn(testCluster);
		Mockito.when(clusterService.getCluster(secondCluster.getId())).thenReturn(secondCluster);
		Mockito.when(clusterService.getCluster(Long.valueOf(9999L))).thenThrow(EntityNotFoundException.class);
		Mockito.when(clusterService.getClustersByPlaylistId(1L)).thenReturn(Arrays.asList(testCluster));
		Mockito.when(clusterService.getClustersByPlaylistId(9999L)).thenReturn(new ArrayList<>());
}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testGetRaspberryById() {
		Raspberry found = raspberryService.getRaspberryById(testRaspberry.getId());

		assertNotNull(found, "Raspberry should be found");
		assertEquals(testRaspberry.getId(), found.getId(), "Raspberry ID doesn't match");
		assertEquals(testRaspberry.getWebAppLp(), found.getWebAppLp(), "WebAppLp doesn't match");
		assertEquals(testRaspberry.getCluster().getId(), found.getCluster().getId(), "Cluster doesn't match");
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testGetNonExistentRaspberry() {
		assertThrows(EntityNotFoundException.class, () -> {
			raspberryService.getRaspberryById(Long.valueOf(9999L));
		}, "Should throw EntityNotFoundException for non-existent ID");
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testGetAllRaspberries() {
		// Create a second raspberry for this test
		Raspberry fourthRaspberry = new Raspberry();
		fourthRaspberry.setCluster(testCluster);
		fourthRaspberry.setWebAppLp(8081);
		fourthRaspberry.setAddress("127.0.0.4");
		raspberryRepository.save(fourthRaspberry);

		// Get all raspberries
		List<Raspberry> foundRaspberries = raspberryService.getAllRaspberries();

		assertEquals(4, foundRaspberries.size(), "Should return 4 raspberries");
		assertTrue(
				foundRaspberries.stream().anyMatch(r -> r.getId().equals(testRaspberry.getId())),
				"Original raspberry should be in the list");
		assertTrue(
				foundRaspberries.stream().anyMatch(r -> r.getId().equals(secondRaspberry.getId())),
				"Second raspberry should be in the list");
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testGetRaspberriesByCluster() {

		// Test getting by cluster object
		List<Raspberry> foundRaspberries = raspberryService.getRaspberriesByCluster(testCluster);
		assertEquals(2, foundRaspberries.size(), "Should return 2 raspberries for test cluster");
		assertTrue(foundRaspberries.stream().allMatch(r -> r.getCluster().getId().equals(testCluster.getId())),
				"All raspberries should belong to test cluster");

		// Test getting by cluster ID - USE THE ACTUAL DYNAMIC ID, not a hardcoded ID
		List<Raspberry> foundRaspberriesById = raspberryService.getRaspberriesByCluster(testCluster.getId());
		assertEquals(2, foundRaspberriesById.size(), "Should return 2 raspberries for test cluster ID");
		assertTrue(foundRaspberriesById.stream().allMatch(r -> r.getCluster().getId().equals(testCluster.getId())),
				"All raspberries should belong to test cluster");

		// Test getting raspberries for second cluster - USE THE DYNAMIC ID
		List<Raspberry> secondClusterRaspberries = raspberryService.getRaspberriesByCluster(secondCluster.getId());
		assertEquals(1, secondClusterRaspberries.size(), "Should return 1 raspberry for second cluster");
		assertEquals(thirdRaspberry.getId(), secondClusterRaspberries.get(0).getId(),
				"Raspberry ID should match");
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testGetRaspberryByIdAndCluster() {
		Optional<Raspberry> found = raspberryService.getRaspberryByIdAndCluster(
				testRaspberry.getId(), testCluster);

		assertTrue(found.isPresent(), "Should find raspberry by ID and cluster");
		assertEquals(testRaspberry.getId(), found.get().getId(), "Raspberry ID should match");
		assertEquals(testRaspberry.getCluster().getId(), found.get().getCluster().getId(),
				"Cluster ID should match");

		// Test with wrong ID
		Optional<Raspberry> notFound = raspberryService.getRaspberryByIdAndCluster(9999L, testCluster);
		assertFalse(notFound.isPresent(), "Should not find raspberry with wrong ID");

		// Create a second cluster
		Cluster secondCluster = new Cluster();
		secondCluster.setName("secondCluster");
		secondCluster.setNet(testCluster.getNet());
		secondCluster.setDefaultPlaylist(testCluster.getDefaultPlaylist());
		clusterRepository.save(secondCluster);

		// Test with wrong cluster
		Optional<Raspberry> wrongCluster = raspberryService.getRaspberryByIdAndCluster(
				testRaspberry.getId(), secondCluster);
		assertFalse(wrongCluster.isPresent(), "Should not find raspberry with wrong cluster");
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testGetRaspberryByIdAndClusterId() {
		Optional<Raspberry> found = raspberryService.getRaspberryByIdAndClusterId(
				testRaspberry.getId(), testCluster.getId());

		assertTrue(found.isPresent(), "Should find raspberry by ID and cluster ID");
		assertEquals(testRaspberry.getId(), found.get().getId(), "Raspberry ID should match");
		assertEquals(testCluster.getId(), found.get().getCluster().getId(), "Cluster ID should match");

		// Test with non-existent cluster ID
		assertThrows(EntityNotFoundException.class, () -> {
			raspberryService.getRaspberryByIdAndClusterId(testRaspberry.getId(), 9999L);
		}, "Should throw EntityNotFoundException for non-existent cluster");

		// Test with non-existent raspberry ID
		Optional<Raspberry> notFound = raspberryService.getRaspberryByIdAndClusterId(9999L, testCluster.getId());
		assertFalse(notFound.isPresent(), "Should not find non-existent raspberry");
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testSaveRaspberry() {
		// Test creating new raspberry
		Raspberry newRaspberry = new Raspberry();
		newRaspberry.setCluster(testCluster);
		newRaspberry.setWebAppLp(9090);
		newRaspberry.setAddress("127.0.0.5");

		Raspberry savedRaspberry = raspberryService.saveRaspberry(newRaspberry);

		assertNotNull(savedRaspberry.getId(), "Saved raspberry should have an ID");
		assertEquals(9090, savedRaspberry.getWebAppLp(), "WebAppLp should match");
		assertEquals(testCluster.getId(), savedRaspberry.getCluster().getId(), "Cluster should match");

		// Verify it was actually saved in the database
		Optional<Raspberry> fromDb = raspberryRepository.findById(savedRaspberry.getId());
		assertTrue(fromDb.isPresent(), "Raspberry should exist in database");
		assertEquals(9090, fromDb.get().getWebAppLp(), "WebAppLp in database should match");

		// Test updating existing raspberry
		testRaspberry.setWebAppLp(8088);
		Raspberry updatedRaspberry = raspberryService.saveRaspberry(testRaspberry);

		assertEquals(8088, updatedRaspberry.getWebAppLp(), "Updated WebAppLp should match");

		// Verify changes were saved to database
		Optional<Raspberry> updatedFromDb = raspberryRepository.findById(testRaspberry.getId());
		assertTrue(updatedFromDb.isPresent(), "Updated raspberry should exist in database");
		assertEquals(8088, updatedFromDb.get().getWebAppLp(), "Updated WebAppLp in database should match");
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testSaveRaspberryValidation() {
		// Get the count before the test
		long countBefore = raspberryRepository.findAll().size();

		// Test null raspberry
		assertThrows(InvalidEntityException.class, () -> {
			raspberryService.saveRaspberry(null);
		}, "Should throw InvalidEntityException for null raspberry");

		// Test null cluster
		Raspberry noCluster = new Raspberry();
		noCluster.setWebAppLp(8080);

		assertThrows(InvalidEntityException.class, () -> {
			raspberryService.saveRaspberry(noCluster);
		}, "Should throw InvalidEntityException for null cluster");

		// Test non-existent cluster
		Cluster nonExistentCluster = new Cluster();
		nonExistentCluster.setId(Long.valueOf(9999L));

		Raspberry withNonExistentCluster = new Raspberry();
		withNonExistentCluster.setCluster(nonExistentCluster);
		withNonExistentCluster.setWebAppLp(8080);

		assertThrows(EntityNotFoundException.class, () -> {
			raspberryService.saveRaspberry(withNonExistentCluster);
		}, "Should throw EntityNotFoundException for non-existent cluster");

		// Test invalid port
		Raspberry invalidPort = new Raspberry();
		invalidPort.setCluster(testCluster);
		invalidPort.setWebAppLp(-1);

		assertThrows(InvalidEntityException.class, () -> {
			raspberryService.saveRaspberry(invalidPort);
		}, "Should throw InvalidEntityException for invalid port");

		// Verify no raspberries were added to the database
		long countAfter = raspberryRepository.findAll().size();
		assertEquals(countBefore, countAfter, "No new raspberries should have been added to the database");
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testDeleteRaspberry() {
		// Save ID before deletion for verification
		Long raspberryId = testRaspberry.getId();

		// Delete the raspberry
		raspberryService.deleteRaspberry(raspberryId);

		// Verify it's actually deleted from the database
		Optional<Raspberry> deleted = raspberryRepository.findById(raspberryId);
		assertFalse(deleted.isPresent(), "Raspberry should be deleted from database");

		// Test non-existent raspberry
		assertThrows(EntityNotFoundException.class, () -> {
			raspberryService.deleteRaspberry(9999L);
		}, "Should throw EntityNotFoundException for non-existent raspberry");
	}

	@Test
	@WithMockUser(username = "user1", authorities = { "NET_USER" })
	public void testUnauthorizedAccess() {
		assertThrows(AccessDeniedException.class, () -> raspberryService.getAllRaspberries(),
				"NET_USER should not be able to access raspberry list");

		assertThrows(AccessDeniedException.class, () -> raspberryService.getRaspberryById(testRaspberry.getId()),
				"NET_USER should not be able to get raspberry by ID");

		assertThrows(AccessDeniedException.class, () -> raspberryService.saveRaspberry(testRaspberry),
				"NET_USER should not be able to save raspberry");

		assertThrows(AccessDeniedException.class, () -> raspberryService.deleteRaspberry(testRaspberry.getId()),
				"NET_USER should not be able to delete raspberry");
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testNotifyPlaylistChange_shouldPostToRaspberries() {
		testCluster.setRaspberries(Collections.singleton(testRaspberry));

		// Build mock response
		ResponseEntity<String> mockResponse = new ResponseEntity<>(HttpStatus.OK);
		when(restTemplate.exchange(
				anyString(),
				eq(HttpMethod.POST),
				any(HttpEntity.class),
				eq(String.class)
		)).thenReturn(mockResponse);

		raspberryService.notifyPlaylistChange(1L, "/addSong/1");

		String expectedUrl = "http://127.0.0.1/playlist/1/addSong/1";

		verify(restTemplate).exchange(
				eq(expectedUrl),
				eq(HttpMethod.POST),
				any(HttpEntity.class),
				eq(String.class)
		);
	}

}