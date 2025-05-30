package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Playlist;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repository for managing {@link Playlist} entities.
 * Provides methods to interact with Playlist data in the database.
 */
public interface PlaylistRepository extends AbstractRepository<Playlist, Long> {

    /**
     * Finds all playlists owned by a specific user.
     *
     * @param userId The ID of the user whose playlists should be retrieved
     * @return A list of playlists belonging to the specified user
     */
    @Query("SELECT p FROM Playlist p WHERE p.owner.id = :userId")
    List<Playlist> findByUserId(@Param("userId") Long userId);

    /**
     * Checks if a playlist with the specified ID exists in the database.
     *
     * @param id The ID of the playlist to check
     * @return True if a playlist with the given ID exists, false otherwise
     */
    Boolean existsById(@Param("id") Long id);
}