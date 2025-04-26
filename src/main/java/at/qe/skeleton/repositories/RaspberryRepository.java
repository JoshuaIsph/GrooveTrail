package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Raspberry;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing {@link Raspberry} entities.
 */
@Repository
public interface RaspberryRepository extends AbstractRepository<Raspberry, Long> {

	/**
	 * Find a raspberry by its ID and cluster
	 * 
	 * @param id      the raspberry ID
	 * @param cluster the cluster to search in
	 * @return the raspberry if found
	 */
	Optional<Raspberry> findByIdAndCluster(Long id, Cluster cluster);

	/**
	 * Find a raspberry by its ID and cluster ID
	 * 
	 * @param id        the raspberry ID
	 * @param clusterId the cluster ID
	 * @return the raspberry if found
	 */
	Optional<Raspberry> findByIdAndClusterId(Long id, Long clusterId);

	/**
	 * Find all raspberries belonging to a specific cluster
	 *
	 * @param cluster the cluster to search raspberries for
	 * @return list of raspberries in the specified cluster
	 */
	List<Raspberry> findByCluster(Cluster cluster);

	/**
	 * Find all raspberries belonging to a specific cluster ID
	 *
	 * @param clusterId the ID of the cluster to search raspberries for
	 * @return list of raspberries in the specified cluster
	 */
	List<Raspberry> findByClusterId(Long clusterId);

	/**
	 * Find a raspberry by its name
	 * 
	 * @param name the raspberry name to search for
	 * @return list of raspberries with the given name
	 */
	List<Raspberry> findByName(String name);

}