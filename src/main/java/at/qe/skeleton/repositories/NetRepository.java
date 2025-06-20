package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.model.Userx;

import java.util.List;

public interface NetRepository extends AbstractRepository<Net, Long> {
    List<Net> findAllByMembersContains(Userx user);

    boolean existsByIdAndMembersContains(Long id, Userx user);

    /**
     * Finds all nets that reference a specific playlist as either their default
     * or current playlist.
     *
     * @param defaultPlaylistId The ID of the playlist to search for as default
     *                          playlist
     * @param currentPlaylistId The ID of the playlist to search for as current
     *                          playlist
     * @return A list of nets that use the specified playlist as default or
     *         current playlist
     */
    List<Net> findByDefaultPlaylistIdOrCurrentPlaylistId(Long defaultPlaylistId, Long currentPlaylistId);
}
