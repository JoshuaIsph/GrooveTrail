package at.qe.skeleton.repositories;

import at.qe.skeleton.model.TimedPlayback;

import java.util.List;

/**
 * Repository for managing {@link TimedPlayback} entities.
 * Provides methods to interact with TimedPlayback data in the database.
 */
public interface TimedPlaybackRepository extends AbstractRepository<TimedPlayback, Long> {

    /**
     * Finds all timed playback entries associated with a specific network.
     *
     * @param id The ID of the network to filter timed playbacks by
     * @return A list of timed playbacks belonging to the specified network
     */
    List<TimedPlayback> findByNet_id(Long id);
}