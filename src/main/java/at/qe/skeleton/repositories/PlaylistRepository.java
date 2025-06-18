package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Playlist;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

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

    /**
     * Finds a playlist with songs by id (no lazy loading of songs)
     *
     * @param id The ID of the playlist
     * @return A playlist if it exists, empty if the playlist does not exist
     */
    @Query("SELECT p FROM Playlist p LEFT JOIN FETCH p.songs WHERE p.id = :id")
    Optional<Playlist> findByIdWithSongs(@Param("id") Long id);
}