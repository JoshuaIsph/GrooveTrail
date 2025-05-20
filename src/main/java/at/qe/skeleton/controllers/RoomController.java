package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.BuildingDTO;
import at.qe.skeleton.dtos.NetDTO;
import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.mappers.RoomMapper;
import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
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
        Room existingRoom = roomService.getRoom(id);
        return ResponseEntity.ok(roomMapper.mapTo(existingRoom));
    }

    @Operation(summary = "Update a room", description = "Update an existing room.")
    @ApiResponse(responseCode = "200", description = "Room updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Room not found.")
    @PutMapping("/{id}")
    public ResponseEntity<RoomDTO> updateRoom(@PathVariable Long id, @RequestBody @Valid RoomDTO dto) {
        Room updated = roomService.updateRoom(id, roomMapper.mapFrom(dto));
        return ResponseEntity.ok(roomMapper.mapTo(updated));
    }

    @Operation(summary = "Delete a room", description = "Delete a room by ID.")
    @ApiResponse(responseCode = "204", description = "Room deleted.")
    @ApiResponse(responseCode = "404", description = "No room found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBuilding(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return ResponseEntity.noContent().build();
    }
}