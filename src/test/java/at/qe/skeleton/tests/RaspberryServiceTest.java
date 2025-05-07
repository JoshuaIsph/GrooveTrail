package at.qe.skeleton.tests;

import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.RaspberryRepository;
import at.qe.skeleton.services.ClusterService;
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
public class RaspberryServiceTest {

	@Autowired
	private RaspberryService raspberryService;

	@MockBean
	private RaspberryRepository raspberryRepository;

	@MockBean
	private ClusterService clusterService;

	@MockBean
	private RestTemplate restTemplate;

	private Raspberry testRaspberry;
	private Cluster testCluster;

	@BeforeEach
	public void setupData() {

		Mockito.reset(raspberryRepository, clusterService);

		// Create test cluster
		testCluster = new Cluster();
		testCluster.setId(1L);
		testCluster.setName("Test Cluster");

		// Create test raspberry
		testRaspberry = new Raspberry();
		testRaspberry.setId(1L);
		testRaspberry.setCluster(testCluster);
		testRaspberry.setWebAppLp(8080);
		testRaspberry.setAddress("127.0.0.1");

		// Setup mock repository behaviors
		when(raspberryRepository.findById(1L)).thenReturn(Optional.of(testRaspberry));
		when(raspberryRepository.findById(9999L)).thenReturn(Optional.empty());
		when(raspberryRepository.findAll()).thenReturn(Arrays.asList(testRaspberry));
		when(raspberryRepository.save(any(Raspberry.class))).thenAnswer(invocation -> {
			Raspberry raspberry = invocation.getArgument(0);
			if (raspberry.getId() == null) {
				raspberry.setId(2L);
			}
			return raspberry;
		});
		when(raspberryRepository.findByCluster(testCluster)).thenReturn(Arrays.asList(testRaspberry));
		when(raspberryRepository.findByClusterId(1L)).thenReturn(Arrays.asList(testRaspberry));
		when(raspberryRepository.findByIdAndCluster(1L, testCluster)).thenReturn(Optional.of(testRaspberry));
		when(raspberryRepository.findByIdAndClusterId(1L, 1L)).thenReturn(Optional.of(testRaspberry));

		// Setup mock cluster service behavior
		when(clusterService.getCluster(1L)).thenReturn(Optional.of(testCluster));
		when(clusterService.getCluster(9999L)).thenReturn(Optional.empty());
		when(clusterService.getClustersByPlaylistId(1L)).thenReturn(Arrays.asList(testCluster));
		when(clusterService.getClustersByPlaylistId(9999L)).thenReturn(new ArrayList<>());
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testGetRaspberryById() {
		Raspberry found = raspberryService.getRaspberryById(1L);

		assertEquals(testRaspberry.getId(), found.getId(), "Raspberry ID doesn't match");
		assertEquals(testRaspberry.getWebAppLp(), found.getWebAppLp(), "WebAppLp doesn't match");

		verify(raspberryRepository).findById(1L);
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testGetNonExistentRaspberry() {
		assertThrows(EntityNotFoundException.class, () -> {
			raspberryService.getRaspberryById(9999L);
		}, "Should throw EntityNotFoundException for non-existent ID");

		verify(raspberryRepository).findById(9999L);
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testGetRaspberry() {
		Optional<Raspberry> found = raspberryService.getRaspberry(1L);

		assertTrue(found.isPresent(), "Raspberry should be found");
		assertEquals(1L, found.get().getId(), "Raspberry ID should match");

		verify(raspberryRepository).findById(1L);
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testGetAllRaspberries() {
		Raspberry secondRaspberry = new Raspberry();
		secondRaspberry.setId(2L);
		secondRaspberry.setCluster(testCluster);
		secondRaspberry.setWebAppLp(8081);

		List<Raspberry> raspberries = Arrays.asList(testRaspberry, secondRaspberry);
		when(raspberryRepository.findAll()).thenReturn(raspberries);

		List<Raspberry> foundRaspberries = raspberryService.getAllRaspberries();

		assertEquals(2, foundRaspberries.size(), "Should return 2 raspberries");
		verify(raspberryRepository).findAll();
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testGetRaspberriesByCluster() {

		Raspberry secondRaspberry = new Raspberry();
		secondRaspberry.setId(2L);
		secondRaspberry.setCluster(testCluster);
		secondRaspberry.setWebAppLp(8081);

		List<Raspberry> raspberries = Arrays.asList(testRaspberry, secondRaspberry);
		when(raspberryRepository.findByCluster(testCluster)).thenReturn(raspberries);
		when(raspberryRepository.findByClusterId(1L)).thenReturn(raspberries);

		List<Raspberry> foundRaspberries = raspberryService.getRaspberriesByCluster(testCluster);
		assertEquals(2, foundRaspberries.size(), "Should return 2 raspberries for cluster");
		verify(raspberryRepository).findByCluster(testCluster);

		List<Raspberry> foundRaspberriesById = raspberryService.getRaspberriesByCluster(1L);
		assertEquals(2, foundRaspberriesById.size(), "Should return 2 raspberries for cluster ID");
		verify(clusterService).getCluster(1L);
		verify(raspberryRepository).findByClusterId(1L);
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testGetRaspberryByIdAndCluster() {
		Optional<Raspberry> found = raspberryService.getRaspberryByIdAndCluster(1L, testCluster);

		assertTrue(found.isPresent(), "Should find raspberry by ID and cluster");
		assertEquals(1L, found.get().getId(), "Raspberry ID should match");

		verify(raspberryRepository).findByIdAndCluster(1L, testCluster);

		// Test non-existent combo
		when(raspberryRepository.findByIdAndCluster(2L, testCluster)).thenReturn(Optional.empty());
		Optional<Raspberry> notFound = raspberryService.getRaspberryByIdAndCluster(2L, testCluster);
		assertFalse(notFound.isPresent(), "Should not find raspberry with wrong ID");
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testGetRaspberryByIdAndClusterId() {
		Optional<Raspberry> found = raspberryService.getRaspberryByIdAndClusterId(1L, 1L);

		assertTrue(found.isPresent(), "Should find raspberry by ID and cluster ID");
		assertEquals(1L, found.get().getId(), "Raspberry ID should match");

		verify(clusterService).getCluster(1L);
		verify(raspberryRepository).findByIdAndClusterId(1L, 1L);

		// Test with non-existent cluster ID
		assertThrows(EntityNotFoundException.class, () -> {
			raspberryService.getRaspberryByIdAndClusterId(1L, 9999L);
		}, "Should throw EntityNotFoundException for non-existent cluster");
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testSaveRaspberry() {
		// Test creating new raspberry
		Raspberry newRaspberry = new Raspberry();
		newRaspberry.setCluster(testCluster);
		newRaspberry.setWebAppLp(9090);

		Raspberry savedRaspberry = raspberryService.saveRaspberry(newRaspberry);

		assertNotNull(savedRaspberry.getId(), "Saved raspberry should have an ID");
		assertEquals(9090, savedRaspberry.getWebAppLp(), "WebAppLp should match");

		// Test updating existing raspberry
		testRaspberry.setWebAppLp(8088);
		Raspberry updatedRaspberry = raspberryService.saveRaspberry(testRaspberry);

		assertEquals(8088, updatedRaspberry.getWebAppLp(), "Updated WebAppLp should match");

		verify(raspberryRepository, Mockito.times(2)).save(any(Raspberry.class));
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testSaveRaspberryValidation() {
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
		nonExistentCluster.setId(9999L);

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

		// Verify no saves were performed
		verify(raspberryRepository, Mockito.never()).save(any(Raspberry.class));
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testDeleteRaspberry() {
		raspberryService.deleteRaspberry(1L);

		verify(raspberryRepository).findById(1L);
		verify(raspberryRepository).delete(testRaspberry);

		// Test non-existent raspberry
		assertThrows(EntityNotFoundException.class, () -> {
			raspberryService.deleteRaspberry(9999L);
		}, "Should throw EntityNotFoundException for non-existent raspberry");

		verify(raspberryRepository).findById(9999L);
		verify(raspberryRepository, Mockito.times(1)).delete(any(Raspberry.class));
	}

	@Test
	@WithMockUser(username = "user", authorities = { "NET_USER" })
	public void testUnauthorizedAccess() {
		assertThrows(AccessDeniedException.class, () -> raspberryService.getAllRaspberries(),
				"NET_USER should not be able to access raspberry list");

		assertThrows(AccessDeniedException.class, () -> raspberryService.getRaspberryById(1L),
				"NET_USER should not be able to get raspberry by ID");

		assertThrows(AccessDeniedException.class, () -> raspberryService.saveRaspberry(testRaspberry),
				"NET_USER should not be able to save raspberry");

		assertThrows(AccessDeniedException.class, () -> raspberryService.deleteRaspberry(1L),
				"NET_USER should not be able to delete raspberry");
	}

	@Test
	@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
	public void testNotifyPlaylistChange_shouldPostToRaspberries() {
		testCluster.setRaspberries(Collections.singletonList(testRaspberry));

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