package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Net;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for managing {@link Cluster} entities.
 * Provides methods to interact with Cluster data in the database.
 */
@Repository
public interface ClusterRepository extends AbstractRepository<Cluster, Long> {

	/**
	 * Finds all clusters belonging to a specific network.
	 *
	 * @param net The network to filter clusters by
	 * @return A list of clusters belonging to the specified network
	 */
	List<Cluster> findByNet(Net net);

	/**
	 * Finds all clusters with the specified name.
	 *
	 * @param name The name to search for
	 * @return A list of clusters matching the given name
	 */
	List<Cluster> findByName(String name);

	/**
	 * Finds all clusters belonging to a network with the specified ID.
	 *
	 * @param netId The ID of the network to filter clusters by
	 * @return A list of clusters belonging to the network with the given ID
	 */
	List<Cluster> findByNetId(Long netId);

	/**
	 * Finds all clusters that reference a specific playlist as either their default
	 * or current playlist.
	 *
	 * @param defaultPlaylistId The ID of the playlist to search for as default
	 *                          playlist
	 * @param currentPlaylistId The ID of the playlist to search for as current
	 *                          playlist
	 * @return A list of clusters that use the specified playlist as default or
	 *         current playlist
	 */
	List<Cluster> findByDefaultPlaylistIdOrCurrentPlaylistId(Long defaultPlaylistId, Long currentPlaylistId);
}