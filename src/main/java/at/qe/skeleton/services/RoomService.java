package at.qe.skeleton.services;

import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.repositories.RoomRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class  RoomService {

    private final RoomRepository roomRepository;

    @Autowired
    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public Optional<Room> loadRoom(Long id) {
        return roomRepository.findById(id);
    }

    public Room toggleNightMode(Long roomId) {
        return roomRepository.findById(roomId)
                .map(room -> {
                    room.setNightModeEnabled(!room.isNightModeEnabled());
                    return roomRepository.save(room);
                })
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id: " + roomId));
    }

    public Room updateNightSchedule(Long roomId, LocalDateTime start, LocalDateTime end) {
        return roomRepository.findById(roomId)
                .map(room -> {
                    room.setNightStartTime(start);
                    room.setNightEndTime(end);
                    return roomRepository.save(room);
                })
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id: " + roomId));
    }

    public List<Room> getRoomsByRaspberry(Raspberry raspberry) {
        return roomRepository.findByRaspberry(raspberry);
    }

    public List<Room> getRoomsByRaspberryId(Long raspberryId) {
        return roomRepository.findByRaspberryId(raspberryId);
    }

    public Optional<Room> getRoomByIdAndRaspberry(Long id, Raspberry raspberry) {
        return roomRepository.findByIdAndRaspberry(id, raspberry);
    }
}