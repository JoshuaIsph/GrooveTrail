package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.mappers.RoomMapper;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.RoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private static final Logger logger = LoggerFactory.getLogger(BuildingController.class);

    private final RoomService roomService;
    private final RoomMapper roomMapper;

    @Autowired
    public RoomController(RoomService roomService, RoomMapper roomMapper) {
        this.roomService = roomService;
        this.roomMapper = roomMapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomDTO> getRoom(@PathVariable Long id) {
        logger.info("GET room with ID: {}", id);
        Room existingRoom = roomService.getRoom(id);
        logger.debug("Found room with ID: {}", id);
        return ResponseEntity.ok(roomMapper.mapTo(existingRoom));
    }

    @GetMapping("/{id}/toggle-night-mode")
    public ResponseEntity<RoomDTO> toggleNightMode(@PathVariable Long id) {
        logger.info("GET toggling night mode for room with ID: {}", id);
        Room updatedRoom = roomService.toggleNightMode(id);
        logger.debug("Toggled night mode for room with ID: {}", id);
        return ResponseEntity.ok(roomMapper.mapTo(updatedRoom));
    }

    @GetMapping("/{id}/nightmode-status")
    public ResponseEntity<RoomDTO> getNightModeStatus(@PathVariable Long id) {
        logger.info("GET night mode status for room with ID: {}", id);
        Room room = roomService.getNightModeStatus(id);
        logger.debug("Retrieved night mode status for room with ID: {}", id);
        return ResponseEntity.ok(roomMapper.mapTo(room));
    }


    @GetMapping("/{id}/night-schedule")
    public ResponseEntity<RoomDTO> getNightSchedule(@PathVariable Long id) {
        logger.info("GET night schedule for room with ID: {}", id);
        Room room = roomService.getNightSchedule(id);
        logger.debug("Retrieved night schedule for room with ID: {}", id);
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