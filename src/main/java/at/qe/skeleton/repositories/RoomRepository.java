package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.model.Room;

import java.util.List;
import java.util.Optional;


public interface RoomRepository extends AbstractRepository<Room, Long>{
    List<Room> findByRaspberry(Raspberry raspberry);
    List<Room> findByRaspberryId(Long raspberryId);
    Optional<Room> findByIdAndRaspberry(Long id, Raspberry raspberry);

}
