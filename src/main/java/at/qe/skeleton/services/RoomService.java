package at.qe.skeleton.services;

import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalTime;
import java.util.Optional;

@Service
@Transactional
public class RoomService {

    private final RoomRepository roomRepository;

    @Autowired
    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public Room getRoom(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id: " + id));
    }

    public Room saveRoom(Room room) {
        return roomRepository.save(room);
    }

    public Room toggleNightMode(Long roomId) {
        return roomRepository.findById(roomId)
                .map(room -> {
                    room.setNightModeEnabled(!room.isNightModeEnabled());
                    return roomRepository.save(room);
                })
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id: " + roomId));
    }

    public Room getNightSchedule(Long roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id: " + roomId));
    }

    public Room getNightModeStatus(Long roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id: " + roomId));
    }


    public Room updateNightSchedule(Long roomId, LocalTime start, LocalTime end) {
        return roomRepository.findById(roomId)
                .map(room -> {
                    room.setNightStartTime(start);
                    room.setNightEndTime(end);
                    return roomRepository.save(room);
                })
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id: " + roomId));
    }
}