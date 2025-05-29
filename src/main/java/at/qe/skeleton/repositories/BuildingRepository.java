package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Building;

import java.util.List;

/**
 * Repository for managing {@link Building} entities.
 * Provides methods to interact with Building data in the database.
 */
public interface BuildingRepository extends AbstractRepository<Building, Long> {

    /**
     * Finds all buildings associated with a specific network.
     *
     * @param netId The ID of the network to filter buildings by
     * @return A list of buildings belonging to the specified network
     */
    List<Building> findByNet_Id(Long netId);
}