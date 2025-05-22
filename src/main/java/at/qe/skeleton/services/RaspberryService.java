package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.RaspberryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing {@link Raspberry} entities.
 * Provides methods for CRUD operations and validations.
 */
@Service
@PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN')")
@Scope("application")
@Transactional
public class RaspberryService {

	private final RaspberryRepository raspberryRepository;
	private final ClusterService clusterService;
	private final RestTemplate restTemplate;

	@Autowired
	public RaspberryService(RaspberryRepository raspberryRepository, ClusterService clusterService, RestTemplate restTemplate) {
		this.raspberryRepository = raspberryRepository;
		this.clusterService = clusterService;
		this.restTemplate = restTemplate;
	}

	/**
	 * Get a specific raspberry by its ID
	 *
	 * @param id the raspberry ID
	 * @return the raspberry if found
	 */
	public Raspberry getRaspberry(Long id) {
		return raspberryRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Raspberry with ID " + id + " not found"));
	}

	/**
	 * Get all raspberries
	 *
	 * @return list of all raspberries
	 */
	public List<Raspberry> getAllRaspberries() {
		return raspberryRepository.findAll();
	}

	/**
	 * Get all raspberries for a specific cluster
	 *
	 * @param clusterId the cluster ID
	 * @return list of raspberries belonging to the cluster
	 */
	public List<Raspberry> getRaspberriesByCluster(Long clusterId) {

		clusterService.getCluster(clusterId);

		return raspberryRepository.findByClusterId(clusterId);
	}

	/**
	 * Get all raspberries for a specific cluster
	 *
	 * @param cluster the cluster
	 * @return list of raspberries belonging to the cluster
	 */
	public List<Raspberry> getRaspberriesByCluster(Cluster cluster) {
		return raspberryRepository.findByCluster(cluster);
	}

	/**
	 * Get a specific raspberry by its ID and cluster
	 * 
	 * @param id      the raspberry ID
	 * @param cluster the cluster to search in
	 * @return the raspberry if found
	 */
	public Optional<Raspberry> getRaspberryByIdAndCluster(Long id, Cluster cluster) {
		return raspberryRepository.findByIdAndCluster(id, cluster);
	}

	/**
	 * Find a raspberry by its ID and cluster ID
	 * 
	 * @param id        the raspberry ID
	 * @param clusterId the cluster ID
	 * @return the raspberry if found
	 */
	@PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
	public Optional<Raspberry> getRaspberryByIdAndClusterId(Long id, Long clusterId) {

		clusterService.getCluster(clusterId);

		return raspberryRepository.findByIdAndClusterId(id, clusterId);
	}

	/**
	 * Get SensorStation by Raspberry
	 *
	 * @param raspberryId the id of the raspberry
	 * @return the assigned SensorStations to the raspberry
	 */
	public List<SensorStation> getSensorStationsByRaspberry(Long raspberryId) {
		Raspberry raspberry = getRaspberry(raspberryId);
		if (raspberry.getSensorStations() == null) {
			return List.of();
		}
		return raspberry.getSensorStations();
	}

	/**
	 * Save or update a raspberry
	 * If the raspberry is new (has no ID), it will be created.
	 * Otherwise, the existing raspberry will be updated.
	 *
	 * @param raspberry the raspberry to save or create
	 * @return the saved raspberry
	 */
	public Raspberry saveRaspberry(Raspberry raspberry) {
		validateRaspberry(raspberry);
		return raspberryRepository.save(raspberry);
	}

	public Raspberry updateRaspberry(Long id, Raspberry updated) {
		Raspberry existing = getRaspberry(id);
		existing.setAddress(updated.getAddress());
		existing.setCluster(updated.getCluster());
		return saveRaspberry(existing);
	}

	/**
	 * Delete a raspberry
	 *
	 * @param id the ID of the raspberry to delete
	 */
	@PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
	public void deleteRaspberry(Long id) {
		Raspberry raspberry = raspberryRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException(
						"Raspberry with ID " + id + " not found"));

		raspberryRepository.delete(raspberry);
	}

	/**
	 * Post to Raspberry API
	 *
	 * @param endpoint the raspberry API endpoint
	 * @param body the body of the POST request
	 */
	//todo: public or private? (usage in playbakcService)
	//added try catch statement to prevent other methods from throwing errors. Logging should be added as soon as available.
	public void postToRaspberry(String endpoint, Object body) {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);

		HttpEntity<Object> requestEntity = new HttpEntity<>(body, headers);

		try {
			ResponseEntity<String> response = restTemplate.exchange(
					endpoint,
					HttpMethod.POST,
					requestEntity,
					String.class
			);

			if (!response.getStatusCode().is2xxSuccessful()) {
				//log.warn("POST to Raspberry failed: status={}, endpoint={}", response.getStatusCode(), endpoint);
			} else {
				//log.info("POST to Raspberry succeeded: {}", endpoint);
			}

		} catch (ResourceAccessException e) {
			//log.warn("Raspberry not reachable at {}: {}", endpoint, e.getMessage());
		} catch (HttpClientErrorException e) {
			//log.warn("Raspberry responded with error {}: {}", e.getStatusCode(), endpoint);
		} catch (Exception e) {
			//log.error("Unexpected error during POST to Raspberry {}: {}", endpoint, e.getMessage(), e);
		}
	}


	/**
	 * Notify Raspberries that are affected by playlist changes
	 *
	 * @param playlistId the playlist ID
	 * @param endpoint the endpoint of the raspberry API to post to
	 */
	public void notifyPlaylistChange(Long playlistId, String endpoint) {
		List<Cluster> clusters = clusterService.getClustersByPlaylistId(playlistId);
		clusters.stream()
				.flatMap(cluster -> cluster.getRaspberries().stream())
				.distinct()
				.forEach(raspberry -> {
					String targetUrl = String.format("http://%s/playlist/%d%s",
							raspberry.getAddress(), playlistId, endpoint);
					postToRaspberry(targetUrl, null);
				});
	}

	/**
	 * Validate a raspberry before saving
	 *
	 * @param raspberry the raspberry to validate
	 */
	private void validateRaspberry(Raspberry raspberry) {
		validateCondition(raspberry != null, "Raspberry must not be null");
		validateCondition(raspberry.getAddress() != null, "Address must not be null");
		validateCondition(!raspberry.getAddress().isEmpty(), "Address must not be empty");
		validateCondition(raspberry.getCluster() != null, "Raspberry must be assigned to a cluster");



		if (raspberry.getId() != null) {
			Raspberry existing = raspberryRepository.findById(raspberry.getId())
					.orElseThrow(() -> new EntityNotFoundException("Raspberry not found"));

			if (!existing.getCluster().getId().equals(raspberry.getCluster().getId())) {
				throw new InvalidEntityException("Raspberry is already assigned to a different cluster");
			}
		}
	}

	/**
	 * Validate a condition
	 *
	 * @param condition the condition to validate
	 * @param message the error message to throw if the condition is not met
	 */
	private void validateCondition(boolean condition, String message) {
		if (!condition) {
			throw new InvalidEntityException(message);
		}
	}
}