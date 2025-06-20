package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.ModeConfig;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.model.Room;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Repository for managing {@link ModeConfig} entities.
 * Provides methods to interact with ModeConfig data in the database.
 */
public interface ModeConfigRepository extends AbstractRepository<ModeConfig, Long> {
    @Query("SELECT c FROM Cluster c WHERE c.modeConfig = :modeConfig")
    Optional<Cluster> findClusterByModeConfig(@Param("modeConfig") ModeConfig modeConfig);
    @Query("SELECT n FROM Net n WHERE n.modeConfig = :modeConfig")
    Optional<Net> findNetByModeConfig(@Param("modeConfig") ModeConfig modeConfig);
    @Query("SELECT r FROM Room r WHERE r.modeConfig = :modeConfig")
    Optional<Room> findRoomByModeConfig(@Param("modeConfig") ModeConfig modeConfig);
}