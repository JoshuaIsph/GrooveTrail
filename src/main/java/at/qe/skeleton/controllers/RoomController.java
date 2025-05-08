package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.mappers.RoomMapper;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.RoomService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;
    private final RoomMapper roomMapper;

    @Autowired
    public RoomController(RoomService roomService, RoomMapper roomMapper) {
        this.roomService = roomService;
        this.roomMapper = roomMapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomDTO> getRoom(@PathVariable Long id) {
        Optional<Room> existingRoom = roomService.loadRoom(id);
        if(existingRoom.isPresent()) {
            return ResponseEntity.ok(roomMapper.mapTo(existingRoom.get()));
        } else {
            return ResponseEntity.notFound().build();
        }

    }

    @GetMapping("/{id}/toggle-night-mode")
    public ResponseEntity<RoomDTO> toggleNightMode(@PathVariable Long id) {
        Room updatedRoom = roomService.toggleNightMode(id);
        return ResponseEntity.ok(roomMapper.mapTo(updatedRoom));
    }

    @GetMapping("/{id}/nightmode-status")
    public ResponseEntity<RoomDTO> getNightModeStatus(@PathVariable Long id) {
        Room room = roomService.getNightModeStatus(id);
        return ResponseEntity.ok(roomMapper.mapTo(room));
    }


    @GetMapping("/{id}/night-schedule")
    public ResponseEntity<RoomDTO> getNightSchedule(@PathVariable Long id) {
        Room room = roomService.getNightSchedule(id);
        return ResponseEntity.ok(roomMapper.mapTo(room));
    }


//    @GetMapping("/{id}/night-schedule")
//    public ResponseEntity<RoomDTO> updateNightSchedule(
//            @PathVariable Long id,
//            @RequestBody RoomDTO roomDTO) {
//        Room updatedRoom = roomService.updateNightSchedule(
//                id,
//                roomDTO.nightStartTime(),
//                roomDTO.nightEndTime()
//        );
//        return ResponseEntity.ok(roomMapper.mapTo(updatedRoom));
//    }
}