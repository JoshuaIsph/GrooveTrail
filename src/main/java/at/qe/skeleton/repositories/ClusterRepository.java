package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Net;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for managing {@link Cluster} entities.
 */
@Repository
public interface ClusterRepository extends AbstractRepository<Cluster, Long> {

	List<Cluster> findByNet(Net net);

	List<Cluster> findByName(String name);

	List<Cluster> findByNetId(Long netId);

	List<Cluster> findByDefaultPlaylistIdOrCurrentPlaylistId(Long defaultPlaylistId, Long currentPlaylistId);
}