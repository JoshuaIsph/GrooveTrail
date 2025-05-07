package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Playlist;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlaylistRepository extends AbstractRepository<Playlist, Long> {
    @Query("SELECT p FROM Playlist p WHERE p.owner.id = :userId")
    List<Playlist> findByUserId(@Param("userId") Long userId);
    Boolean existsById(@Param("id") Long id);

}
