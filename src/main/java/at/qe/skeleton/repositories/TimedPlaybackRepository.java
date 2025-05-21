package at.qe.skeleton.repositories;

import at.qe.skeleton.model.TimedPlayback;

import java.util.List;

public interface TimedPlaybackRepository extends AbstractRepository<TimedPlayback, Long> {
    List<TimedPlayback> findByNet_id(Long id);
}
