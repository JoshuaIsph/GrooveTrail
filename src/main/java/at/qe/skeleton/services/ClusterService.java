package at.qe.skeleton.services;

import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.ClusterRepository;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;

import at.qe.skeleton.repositories.RaspberryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@PreAuthorize("isAuthenticated()")
public class ClusterService {

	private final ClusterRepository clusterRepository;
	private final NetService netService;
	private final PlaylistLookupService playlistLookupService;
	private final ModeConfigService modeConfigService;
	private final NotificationService notificationService;
	private final RaspberryRepository raspberryRepository;

	@Autowired
	public ClusterService(ClusterRepository clusterRepository, NetService netService,
						  PlaylistLookupService playlistLookupService, ModeConfigService modeConfigService,
						  NotificationService notificationService, RaspberryRepository raspberryRepository) {
		this.modeConfigService = modeConfigService;
		this.clusterRepository = clusterRepository;
		this.netService = netService;
		this.playlistLookupService = playlistLookupService;
		this.notificationService = notificationService;
		this.raspberryRepository = raspberryRepository;
	}

	/**
	 * Get a specific cluster by its ID
	 *
	 * @param id the cluster ID
	 * @return the cluster if found
	 */
	@PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN', 'NET_USER')")
	public Cluster getCluster(Long id) {

		return clusterRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Cluster with ID " + id + " not found"));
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
	 * Get all clusters with a specific playlist either as the default playlist or
	 * current playlist.
	 *
	 * @param playlistId the playlist ID
	 * @return list of clusters having that playlist
	 */
	@PreAuthorize("isAuthenticated()")
	public List<Cluster> getClustersByPlaylistId(Long playlistId) {
		return clusterRepository.findByDefaultPlaylistIdOrCurrentPlaylistId(playlistId, playlistId);
	}

	/**
	 * Get all raspberries inside a cluster
	 *
	 * @param id the cluster ID
	 * @return list of raspberries inside the cluster, or an empty list
	 */
	@PreAuthorize("isAuthenticated()")
	public List<Raspberry> getRaspberriesByClusterId(Long id) {
		return raspberryRepository.findByClusterId(id);
	}

	/**
	 * Save or update a cluster
	 *
	 * @param cluster the cluster to save
	 * @return the saved cluster
	 */
	@PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
	@Transactional
	public Cluster saveCluster(Cluster cluster) {
		validateCluster(cluster);
		Cluster saved = clusterRepository.save(cluster);

		notificationService.sendNotification(
				"created cluster \"" + saved.getName() + "\" in net \"" + saved.getNet().getName() + "\"",
				saved.getNet().getMembers(),
				RefetchEntityType.CLUSTER,
				saved.getId(),
				RefetchActionType.CREATE);

		return saved;
	}

	/**
	 * Update the playback state of the cluster
	 * @param clusterId the id of the cluster
	 */
	@PreAuthorize("isAuthenticated()")
	public void updateIsPlaying(Long clusterId, Boolean isPlaying) {
		Cluster cluster = getCluster(clusterId);
		cluster.setIsPlaying(isPlaying);
		clusterRepository.save(cluster);
	}

	/**
	 * Update the current playlist of the cluster
	 * @param clusterId the id of the cluster
	 */
	@PreAuthorize("isAuthenticated()")
	public void updateCurrentPlaylist(Long clusterId, Playlist playlist) {
		Cluster cluster = getCluster(clusterId);
		cluster.setCurrentPlaylist(playlist);
		clusterRepository.save(cluster);
	}

	/**
	 * Update the current songId of the cluster
	 * @param clusterId the id of the cluster
	 */
	@PreAuthorize("isAuthenticated()")
	public void updateCurrentSong(Long clusterId, Long songId) {
		Cluster cluster = getCluster(clusterId);
		cluster.setCurrentSongId(songId);
		clusterRepository.save(cluster);
	}

	/**
	 * Update the current start time stamp of the cluster
	 * @param clusterId the id of the cluster
	 */
	@PreAuthorize("isAuthenticated()")
	public void updateStartTimeStamp(Long clusterId, LocalDateTime startTimeStamp) {
		Cluster cluster = getCluster(clusterId);
		cluster.setStartTimeStamp(startTimeStamp);
		clusterRepository.save(cluster);
	}

	/**
	 * Update the current stop time stamp of the cluster
	 * @param clusterId the id of the cluster
	 */
	@PreAuthorize("isAuthenticated()")
	public void updateStopTimeStamp(Long clusterId, LocalDateTime endTimeStamp) {
		Cluster cluster = getCluster(clusterId);
		cluster.setStopTimeStamp(endTimeStamp);
		clusterRepository.save(cluster);
	}

	/**
	 * Updates an existing cluster with new details
	 *
	 * @param id             ID of the cluster to update
	 * @param clusterDetails Updated cluster information
	 * @return The updated cluster
	 * @throws EntityNotFoundException if the cluster doesn't exist
	 */
	@PreAuthorize("isAuthenticated()")
	@Transactional
	public Cluster updateCluster(Long id, Cluster clusterDetails) {

		Cluster existingCluster = clusterRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Cluster with ID " + id + " not found"));

		validateCluster(clusterDetails);
		existingCluster.setName(clusterDetails.getName());
		Playlist defaultPlaylist = playlistLookupService.getPlaylist(clusterDetails.getDefaultPlaylist().getId())
				.orElseThrow(() -> new EntityNotFoundException("Default playlist not found"));

		Playlist currentPlaylist = null;
		if (clusterDetails.getCurrentPlaylist() != null) {
			currentPlaylist = playlistLookupService.getPlaylist(clusterDetails.getCurrentPlaylist().getId())
					.orElseThrow(() -> new EntityNotFoundException("Current playlist not found"));
		}
		// existingCluster.setNet(clusterDetails.getNet()); //not sure if this is
		// allowed
		existingCluster.setDefaultPlaylist(defaultPlaylist);
		existingCluster.setCurrentPlaylist(currentPlaylist);
		existingCluster.setIsPlaying(clusterDetails.isPlaying());
		existingCluster.setRaspberries(new HashSet<>(clusterDetails.getRaspberries()));
		if (!existingCluster.getModeConfig().equals(clusterDetails.getModeConfig())) {
			ModeConfig updated = modeConfigService.updateModeConfig(existingCluster.getModeConfig(),
					clusterDetails.getModeConfig());
			existingCluster.setModeConfig(updated);
			getRaspberriesByClusterId(existingCluster.getId());
			notificationService.notifyCluster(List.of(existingCluster));
		}

		notificationService.sendNotification(
				"updated cluster \"" + existingCluster.getName() + "\" in net \"" + existingCluster.getNet().getName() + "\"",
				existingCluster.getNet().getMembers(),
				RefetchEntityType.CLUSTER,
				existingCluster.getId(),
				RefetchActionType.UPDATE);

		return clusterRepository.save(existingCluster);
	}

	/**
	 * Update the mode configuration of a cluster
	 *
	 * @param clusterId the ID of the cluster to update
	 * @param updated   the new mode configuration to set
	 * @return the updated cluster
	 */
	@PreAuthorize("isAuthenticated()")
	public Cluster updateModeConfig(Long clusterId, ModeConfig updated) {
		if (updated == null) {
			throw new InvalidEntityException("ModeConfig cannot be null");
		}
		Cluster cluster = getCluster(clusterId);
		ModeConfig modeConfig = modeConfigService.updateModeConfig(cluster.getModeConfig(), updated);
		cluster.setModeConfig(modeConfig);
		notificationService.sendNotification(
				"updated mode configurations of cluster \"" + cluster.getName() + "\" in net \"" + cluster.getNet().getName() + "\"",
				cluster.getNet().getMembers(),
				RefetchEntityType.CLUSTER,
				cluster.getId(),
				RefetchActionType.UPDATE);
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
	public Cluster moveRaspberry(Long sourceClusterId, Long targetClusterId, Long raspberryId) {
		// Verify both clusters exist
		Cluster sourceCluster = clusterRepository.findById(sourceClusterId)
				.orElseThrow(() -> new EntityNotFoundException(
						"Source cluster with ID " + sourceClusterId + " not found"));

		Cluster targetCluster = clusterRepository.findById(targetClusterId)
				.orElseThrow(() -> new EntityNotFoundException(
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
			throw new EntityNotFoundException(
					"Raspberry with ID " + raspberryId + " not found in source cluster");
		}

		if (sourceCluster.getRaspberries() != null) {
			sourceCluster.getRaspberries().removeIf(r -> r.getId().equals(raspberryId));
			clusterRepository.save(sourceCluster);
		}

		raspberry.setCluster(targetCluster);

		if (targetCluster.getRaspberries() == null) {
			targetCluster.setRaspberries(new HashSet<>());
		}

		if (targetCluster.getRaspberries().stream()
				.noneMatch(r -> r.getId() != null && r.getId().equals(raspberryId))) {
			targetCluster.getRaspberries().add(raspberry);
		}

		notificationService.notifyCluster(List.of(targetCluster));

		return clusterRepository.save(targetCluster);
	}

	/**
	 * Delete a cluster
	 *
	 * @param id the ID of the cluster to delete
	 */
	@PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
	@Transactional
	public void deleteCluster(Long id) {
		Cluster cluster = clusterRepository.findById(id)
				.orElseThrow(() -> new InvalidEntityException(
						"Cluster with ID " + id + " not found"));

		cluster.setModeConfig(null);
		clusterRepository.save(cluster);

		clusterRepository.delete(cluster);
		notificationService.sendNotification(
				"deleted cluster \"" + cluster.getName() + "\" from net \"" + cluster.getNet().getName() + "\"",
				cluster.getNet().getMembers(),
				RefetchEntityType.CLUSTER,
				cluster.getId(),
				RefetchActionType.DELETE);
	}

	/**
	 * Validate a cluster before saving
	 *
	 * @param cluster the cluster to validate
	 */
	private void validateCluster(Cluster cluster) {
		if (cluster.getName() == null || cluster.getName().trim().isEmpty()) {
			throw new InvalidEntityException("Cluster name cannot be empty");
		}

		if (cluster.getNet() == null) {
			throw new InvalidEntityException("Cluster must be assigned to a net");
		}

		if (cluster.getDefaultPlaylist() == null) {
			throw new InvalidEntityException("Cluster must be assigned a playlist");
		}

		if (cluster.getModeConfig() == null) {
			throw new InvalidEntityException("Cluster must have a mode configuration");
		}

		try {
			netService.getNet(cluster.getNet().getId());
		} catch (EntityNotFoundException e) {
			throw new InvalidEntityException("Net with ID " + cluster.getNet().getId() + " not found");
		}

		// Validation check extracted to a separate service to remove circular
		// dependency
		playlistLookupService.getPlaylist(cluster.getDefaultPlaylist().getId()).orElseThrow(
				() -> new InvalidEntityException("Referenced playlist does not exist"));
	}

	/**
	 * Merges two clusters from the same net by moving all raspberries from the
	 * source cluster to the target cluster.
	 * The source cluster is deleted after merging.
	 *
	 * @param sourceClusterId   ID of the source cluster (will be deleted)
	 * @param targetClusterId   ID of the target cluster (will receive all
	 *                          raspberries)
	 * @param useSourcePlaylist if true, the target cluster will inherit the
	 *                          playlist from the source cluster;
	 *                          if false or null, keep the target cluster's playlist
	 * @return the updated target cluster
	 */
	@PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
	@Transactional // TODO for now ModeConfig is not considerd while merging, use case discussion?
	public Cluster mergeClusters(Long sourceClusterId, Long targetClusterId, Boolean useSourcePlaylist) {

		Cluster sourceCluster = clusterRepository.findById(sourceClusterId)
				.orElseThrow(() -> new EntityNotFoundException(
						"Source cluster with ID " + sourceClusterId + " not found"));

		Cluster targetCluster = clusterRepository.findById(targetClusterId)
				.orElseThrow(() -> new EntityNotFoundException(
						"Target cluster with ID " + targetClusterId + " not found"));

		if (sourceClusterId.equals(targetClusterId)) {
			return targetCluster;
		}

		// Check here might be redundant depending on frontend validation
		if (!sourceCluster.getNet().getId().equals(targetCluster.getNet().getId())) {
			throw new InvalidEntityException(
					"Cannot merge clusters from different nets");
		}

		// Handle playlist selection - if useSourcePlaylist is true, use source playlist
		// otherwise default to keeping the target cluster's playlist
		if (Boolean.TRUE.equals(useSourcePlaylist) && sourceCluster.getDefaultPlaylist() != null) {
			targetCluster.setDefaultPlaylist(sourceCluster.getDefaultPlaylist());
		}

		if (targetCluster.getRaspberries() == null) {
			targetCluster.setRaspberries(new HashSet<>());
		}

		if (sourceCluster.getRaspberries() != null && !sourceCluster.getRaspberries().isEmpty()) {
			List<Raspberry> raspberriesToMove = new ArrayList<>(sourceCluster.getRaspberries());

			for (Raspberry raspberry : raspberriesToMove) {
				raspberry.setCluster(targetCluster);
				targetCluster.getRaspberries().add(raspberry);
			}

		}
		Cluster updatedTargetCluster = clusterRepository.save(targetCluster);


		notificationService.sendNotification(
				"merged cluster \"" + sourceCluster.getName() + "\" into \"" + updatedTargetCluster.getName() + "\"",
				updatedTargetCluster.getNet().getMembers(),
				RefetchEntityType.CLUSTER,
				updatedTargetCluster.getId(),
				RefetchActionType.UPDATE
		);

		//clusterRepository.delete(sourceCluster);
		deleteCluster(sourceClusterId);

		return updatedTargetCluster;
	}

	/**
	 * Splits a cluster by moving specified raspberries to a new cluster.
	 *
	 * @param sourceClusterId   ID of the source cluster
	 * @param newClusterName    name for the new cluster
	 * @param raspberryIds      list of raspberry IDs to move to the new cluster
	 * @param useSourcePlaylist if true, the new cluster will inherit the source
	 *                          cluster's playlist
	 *                          if false or null, a playlist must be specified
	 * @param playlistId        ID of the playlist to use for the new cluster
	 *                          (required if useSourcePlaylist is false)
	 * @return the newly created cluster
	 */
	@PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
	@Transactional
	public Cluster splitCluster(Long sourceClusterId, String newClusterName, Set<Long> raspberryIds,
			Boolean useSourcePlaylist, Long playlistId) {

		Cluster sourceCluster = clusterRepository.findById(sourceClusterId)
				.orElseThrow(() -> new EntityNotFoundException(
						"Source cluster with ID " + sourceClusterId + " not found"));

		if (sourceCluster.getRaspberries() == null || sourceCluster.getRaspberries().isEmpty()) {
			throw new InvalidEntityException(
					"Source cluster has no raspberries to move");
		}

		if (raspberryIds == null || raspberryIds.isEmpty()) {
			throw new InvalidEntityException(
					"At least one raspberry must be specified for the new cluster");
		}

		ModeConfig sourceModeConfig = sourceCluster.getModeConfig();
		ModeConfig newModeConfig = new ModeConfig();

		// Copy properties from source ModeConfig
		if (sourceModeConfig != null) {
			newModeConfig.setEco(sourceModeConfig.isEco());
			newModeConfig.setNightMode(sourceModeConfig.isNightMode());
			newModeConfig.setEcoTimeout(sourceModeConfig.getEcoTimeout());
			newModeConfig.setNightStartTime(sourceModeConfig.getNightStartTime());
			newModeConfig.setNightEndTime(sourceModeConfig.getNightEndTime());
			newModeConfig.setAssignedTimedPlaybacks(new ArrayList<>());

			// If the source has timed playbacks, copy them to the new config
			if (sourceModeConfig.getAssignedTimedPlaybacks() != null) {
				newModeConfig.getAssignedTimedPlaybacks().addAll(sourceModeConfig.getAssignedTimedPlaybacks());
			}
		}

		modeConfigService.saveModeConfig(newModeConfig);

		Cluster newCluster = new Cluster();
		newCluster.setName(newClusterName);
		newCluster.setNet(sourceCluster.getNet());
		newCluster.setRaspberries(new HashSet<>());
		newCluster.setModeConfig(newModeConfig);

		if (Boolean.TRUE.equals(useSourcePlaylist)) {
			newCluster.setDefaultPlaylist(sourceCluster.getDefaultPlaylist());
		} else if (playlistId != null) {
			Playlist playlist = playlistLookupService.getPlaylist(playlistId)
					.orElseThrow(() -> new EntityNotFoundException(
							"Playlist with ID " + playlistId + " not found"));
			newCluster.setDefaultPlaylist(playlist);
		} else {
			throw new InvalidEntityException(
					"Either useSourcePlaylist must be true or a valid playlistId must be provided");
		}

		saveCluster(newCluster);
		Set<Raspberry> movedRaspberries = new HashSet<>();

		if (sourceCluster.getRaspberries() != null) {
			for (Raspberry raspberry : sourceCluster.getRaspberries()) {
				if (raspberryIds.contains(raspberry.getId())) {
					raspberry.setCluster(newCluster);
					newCluster.getRaspberries().add(raspberry);
					movedRaspberries.add(raspberry);
				}
			}
		}

		if (movedRaspberries.isEmpty()) {
			throw new InvalidEntityException(
					"None of the specified raspberry IDs were found in the source cluster");
		}

		sourceCluster.getRaspberries().removeAll(movedRaspberries);
		clusterRepository.save(sourceCluster);

		notificationService.sendNotification(
				"split cluster \"" + newClusterName + "\" from \"" + sourceCluster.getName() + "\"",
				sourceCluster.getNet().getMembers(),
				RefetchEntityType.CLUSTER,
				sourceCluster.getId(),
				RefetchActionType.UPDATE
		);

		return clusterRepository.save(newCluster);
	}
}