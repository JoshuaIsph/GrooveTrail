package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Net;
import at.qe.skeleton.model.Userx;

import java.util.List;

public interface NetRepository extends AbstractRepository<Net, Long> {
    List<Net> findAllByMembersContains(Userx user);

    boolean existsByIdAndMembersContains(Long id, Userx user);
}
