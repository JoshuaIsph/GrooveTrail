package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Net;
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

    /**
     * Finds all timedPlaybacks that reference a specific playlist as either their default
     * or current playlist.
     *
     * @param defaultPlaylistId The ID of the playlist to search for as default
     *                          playlist
     * @return A list of timedPlaybacks that use the specified playlist as default or
     *         current playlist
     */
    List<TimedPlayback> findByPlaylistId(Long defaultPlaylistId);
}