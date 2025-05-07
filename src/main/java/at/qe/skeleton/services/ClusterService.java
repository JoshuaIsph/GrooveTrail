package at.qe.skeleton.services;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.repositories.ClusterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ClusterService {

	private final ClusterRepository clusterRepository;
	private final NetService netService;
	private final PlaylistValidator playlistValidator;

	@Autowired
	public ClusterService(ClusterRepository clusterRepository, NetService netService, PlaylistValidator playlistValidator) {
		this.clusterRepository = clusterRepository;
		this.netService = netService;
		this.playlistValidator = playlistValidator;
	}

	/**
	 * Get a specific cluster by its ID
	 *
	 * @param id the cluster ID
	 * @return the cluster if found
	 */
	@PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
	public Optional<Cluster> getCluster(Long id) {
		return clusterRepository.findById(id);
	}

	/**
	 * Get all clusters
	 *
	 * @return list of all clusters
	 */
	@PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
	public List<Cluster> getAllClusters() {
		return clusterRepository.findAll();
	}

	/**
	 * Get all clusters for a specific net
	 *
	 * @param netId the net ID
	 * @return list of clusters belonging to the net
	 */
	@PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
	public List<Cluster> getClustersByNet(Long netId) {
		Net net = netService.getNet(netId)
				.orElseThrow(
						() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Net with ID " + netId + " not found"));
		return clusterRepository.findByNet(net);
	}

	/**
	 * Get all clusters with a specific playlist either as the default playlist or current playlist.
	 *
	 * @param playlistId the playlist ID
	 * @return list of clusters having that playlist
	 */
	@PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
	public List<Cluster> getClustersByPlaylistId(Long playlistId) {
		return clusterRepository.findByDefaultPlaylistIdOrCurrentPlaylistId(playlistId, playlistId);
	}

	/**
	 * Save or update a cluster
	 *
	 * @param cluster the cluster to save
	 * @return the saved cluster
	 */
	@PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
	public Cluster saveCluster(Cluster cluster) {
		validateCluster(cluster);
		return clusterRepository.save(cluster);
	}

	/**
	 * Move a raspberry from one cluster to another
	 *
	 * @param sourceClusterId the ID of the source cluster
	 * @param targetClusterId the ID of the target cluster
	 * @param raspberryId     the ID of the raspberry to move
	 * @return the updated target cluster
	 */
	@PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
	@Transactional
	public Cluster moveRaspberryBetweenClusters(Long sourceClusterId, Long targetClusterId, Long raspberryId) {
		// Verify both clusters exist
		Cluster sourceCluster = clusterRepository.findById(sourceClusterId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Source cluster with ID " + sourceClusterId + " not found"));

		Cluster targetCluster = clusterRepository.findById(targetClusterId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Target cluster with ID " + targetClusterId + " not found"));

		// Find the raspberry in the source cluster
		Raspberry raspberry = null;
		boolean found = false;

		if (sourceCluster.getRaspberries() != null) {
			for (Raspberry r : sourceCluster.getRaspberries()) {
				if (r.getId().equals(raspberryId)) {
					raspberry = r;
					found = true;
					break;
				}
			}
		}

		if (!found) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Raspberry with ID " + raspberryId + " not found in source cluster");
		}

		if (sourceCluster.getRaspberries() != null) {
			sourceCluster.getRaspberries().removeIf(r -> r.getId().equals(raspberryId));
			clusterRepository.save(sourceCluster);
		}

		raspberry.setCluster(targetCluster);

		if (targetCluster.getRaspberries() == null) {
			targetCluster.setRaspberries(new ArrayList<>());
		}

		if (targetCluster.getRaspberries().stream()
				.noneMatch(r -> r.getId() != null && r.getId().equals(raspberryId))) {
			targetCluster.getRaspberries().add(raspberry);
		}

		return clusterRepository.save(targetCluster);
	}

	/**
	 * Delete a cluster
	 *
	 * @param id the ID of the cluster to delete
	 */
	@PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
	public void deleteCluster(Long id) {
		Cluster cluster = clusterRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Cluster with ID " + id + " not found"));

		clusterRepository.delete(cluster);
	}

	/**
	 * Validate a cluster before saving
	 *
	 * @param cluster the cluster to validate
	 */
	private void validateCluster(Cluster cluster) {
		if (cluster.getName() == null || cluster.getName().trim().isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cluster name cannot be empty");
		}

		if (cluster.getNet() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cluster must be assigned to a net");
		}

		// for now but not sure if this should hold in general
		if (cluster.getDefaultPlaylist() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cluster must be assigned a playlist");
		}

		// Verify that the net exists
		netService.getNet(cluster.getNet().getId())
				.orElseThrow(
						() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Referenced net does not exist"));

		// Verify that the playlist exists
		// Validation check extracted to a separate service to remove circular dependency
		if (!playlistValidator.idExists(cluster.getDefaultPlaylist().getId())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Referenced playlist does not exist");
		}
	}
}