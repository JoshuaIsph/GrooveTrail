package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Building;

import java.util.List;

public interface BuildingRepository extends AbstractRepository<Building, Long> {
    List<Building> findByNet_Id(Long netId);
}
