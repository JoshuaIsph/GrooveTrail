package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.dtos.SensorStationDTO;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.mappers.RoomMapper;
import at.qe.skeleton.mappers.SensorStationMapper;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.services.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private static final Logger logger = LoggerFactory.getLogger(BuildingController.class);

    private final RoomService roomService;
    private final RoomMapper roomMapper;
    private final SensorStationMapper sensorStationMapper;

    @Autowired
    public RoomController(RoomService roomService, RoomMapper roomMapper, SensorStationMapper sensorStationMapper) {
        this.roomService = roomService;
        this.roomMapper = roomMapper;
        this.sensorStationMapper = sensorStationMapper;
    }

    @ApiResponse(responseCode = "200", description = "Room found.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Room not found.")
    @GetMapping("/{id}")
    public ResponseEntity<RoomDTO> getRoom(@PathVariable Long id) {
        logger.info("GET room with ID: {}", id);
        Room existingRoom = roomService.getRoom(id);
        logger.debug("Found room with ID: {}", id);
        return ResponseEntity.ok(roomMapper.mapTo(existingRoom));
    }

    @Operation(summary = "Get SensorStation of a Room", description = "Get the SensorStation of a Room.")
    @ApiResponse(responseCode = "200", description = "SensorStation of the room.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Room has no Sensorstation not found.")
    @GetMapping("/{id}/sensorStation")
    public ResponseEntity<SensorStationDTO> getSensorStation(@PathVariable Long id) {
        logger.info("GET SensorStation for room with ID: {}", id);
        SensorStation station = roomService.getSensorStationOfRoom(id);
        logger.debug("Found SensorStation for room with ID: {}", id);
        return ResponseEntity.ok(sensorStationMapper.mapTo(station));
    }

    @Operation(summary = "Update a room", description = "Update an existing room.")
    @ApiResponse(responseCode = "200", description = "Room updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Room not found.")
    @PutMapping("/{id}")
    public ResponseEntity<RoomDTO> updateRoom(@PathVariable Long id, @RequestBody @Valid RoomDTO dto) {
        logger.info("PUT updating room with ID: {}", id);
        Room updated = roomService.updateRoom(id, roomMapper.mapFrom(dto));
        logger.debug("Updated room with ID: {}", id);
        return ResponseEntity.ok(roomMapper.mapTo(updated));
    }

    @Operation(summary = "Toggle nightmode in room", description = "Toggle nightmode in room.")
    @ApiResponse(responseCode = "200", description = "Room updated.")
    @ApiResponse(responseCode = "404", description = "Room not found.")
    @PatchMapping("/{id}/toggle-nightmode")
    public ResponseEntity<RoomDTO> toggleNightmode(@PathVariable Long id) {
        logger.info("Patch toggling nightmode for room with ID: {}", id);
        Room updated = roomService.toggleNightmode(id);
        logger.debug("Toggled nightmode for room with ID: {}", id);
        return ResponseEntity.ok(roomMapper.mapTo(updated));
    }

    @Operation(summary = "Delete a room", description = "Delete a room by ID.")
    @ApiResponse(responseCode = "204", description = "Room deleted.")
    @ApiResponse(responseCode = "404", description = "No room found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        logger.info("DELETE room with ID: {}", id);
        roomService.deleteRoom(id);
        logger.debug("Deleted room with ID: {}", id);
        return ResponseEntity.noContent().build();
    }

    // TODO INCLUDE IN TESTS
    @Operation(summary = "Get all rooms without sensor stations by net", description = "Get all rooms that don't have a sensor station assigned in a specific net.")
    @ApiResponse(responseCode = "200", description = "List of rooms without sensor stations in the specified net.")
    @GetMapping("/without-sensor-station/by-net/{netId}")
    public ResponseEntity<List<RoomDTO>> getRoomsWithoutSensorStationByNet(@PathVariable Long netId) {
        logger.info("GET rooms without sensor stations for net with ID: {}", netId);
        List<Room> rooms = roomService.getRoomsWithoutSensorStationByNet(netId);
        List<RoomDTO> roomDTOs = rooms.stream()
                .map(roomMapper::mapTo)
                .collect(Collectors.toList());
        logger.debug("Found {} rooms without sensor stations in net with ID: {}", roomDTOs.size(), netId);
        return ResponseEntity.ok(roomDTOs);
    }
}