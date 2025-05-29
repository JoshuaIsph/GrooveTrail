package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.mappers.*;
import at.qe.skeleton.model.Building;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.BuildingService;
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

@RestController
@RequestMapping("/api/buildings")
public class BuildingController {
    private static final Logger logger = LoggerFactory.getLogger(BuildingController.class);

    private final BuildingService buildingService;
    private final BuildingMapper buildingMapper;
    private final BuildingCreateMapper buildingCreateMapper;
    private final RoomMapper roomMapper;
    private final RoomCreateMapper roomCreateMapper;

    @Autowired
    public BuildingController(
            BuildingService playlistService,
            BuildingMapper buildingMapper,
            BuildingCreateMapper buildingCreateMapper,
            RoomMapper roomMapper, RoomCreateMapper roomCreateMapper) {
        this.buildingService = playlistService;
        this.buildingMapper = buildingMapper;
        this.buildingCreateMapper = buildingCreateMapper;
        this.roomCreateMapper = roomCreateMapper;
        this.roomMapper = roomMapper;
    }

    @Operation(summary = "Get all buildings", description = "Get all existing buildings.")
    @ApiResponse(responseCode = "200", description = "All nets returned.")
    @GetMapping
    public ResponseEntity<List<BuildingDTO>> getAllBuildings() {
        logger.info("GET all buildings");
        List<BuildingDTO> response = buildingService.getAllBuildings().stream()
                .map(buildingMapper::mapTo)
                .toList();
        logger.debug("Found {} buildings", response.size());
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get building by id", description = "Get building by ID.")
    @ApiResponse(responseCode = "200", description = "The building found.")
    @ApiResponse(responseCode = "404", description = "No building found.")
    @GetMapping("/{id}")
    public ResponseEntity<BuildingDTO> getBuildingById(@PathVariable Long id) {
        logger.info("GET building with id: {}", id);
        Building building = buildingService.getBuilding(id);
        logger.debug("Found building with id: {}", id);
        return ResponseEntity.ok(buildingMapper.mapTo(building));
    }


    @Operation(summary = "Get buildings by Net ID")
    @ApiResponse(responseCode = "200", description = "List of buildings returned.")
    @GetMapping("/by-net/{netId}")
    public ResponseEntity<List<BuildingDTO>> getBuildingsByNet(@PathVariable Long netId) {
        List<Building> buildings = buildingService.getBuildingsByNet(netId);
        List<BuildingDTO> result = buildings.stream()
                .map(buildingMapper::mapTo)
                .toList();

        return ResponseEntity.ok(result);
    }


    @Operation(summary = "Get rooms of a building", description = "Get rooms of a building.")
    @ApiResponse(responseCode = "200", description = "All rooms from the building returned.")
    @GetMapping("/{id}/rooms")
    public ResponseEntity<List<RoomDTO>> getRoomsByBuilding(@PathVariable Long id) {
        List<RoomDTO> roomDTOList = buildingService.getRoomsByBuilding(id).stream()
                .map(roomMapper::mapTo)
                .toList();
        return ResponseEntity.ok(roomDTOList);
    }

    @Operation(summary = "Create a building", description = "Create a new building.")
    @ApiResponse(responseCode = "201", description = "Building created.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping
    public ResponseEntity<BuildingDTO> createBuilding(@RequestBody @Valid BuildingCreateDTO dto) {
        logger.info("POST create new building");
        Building building = buildingCreateMapper.mapFrom(dto);
        building = buildingService.saveBuilding(building);
        logger.debug("Created building with id: {}", building.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(buildingMapper.mapTo(building));
    }

    @Operation(summary = "Add existing room to building", description = "Add existing room to building.")
    @ApiResponse(responseCode = "201", description = "Room added to building.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping("/{id}/rooms")
    public ResponseEntity<BuildingDTO> addNewRoomToBuilding(
            @PathVariable Long id,
            @RequestBody RoomCreateDTO dto
    ) {
        logger.info("POST add new room to building with id: {}", id);
        Room room = roomMapper.mapFrom(dto);
        Room room = roomCreateMapper.mapFrom(dto);
        Building building = buildingService.addNewRoomToBuilding(id, room);
        logger.debug("Added new room to building with id: {}", id);
        return ResponseEntity.ok(buildingMapper.mapTo(building));
    }

    @Operation(summary = "Update a building", description = "Update an existing building.")
    @ApiResponse(responseCode = "200", description = "Building updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Building not found.")
    @PutMapping("/{id}")
    public ResponseEntity<BuildingDTO> updateBuilding(@PathVariable Long id, @RequestBody @Valid BuildingDTO dto) {
        logger.info("PUT update building with id: {}", id);
        Building updated = buildingService.updateBuilding(id, buildingMapper.mapFrom(dto));
        logger.debug("Updated building with id: {}", id);
        return ResponseEntity.ok(buildingMapper.mapTo(updated));
    }

    @Operation(summary = "Delete a building", description = "Delete a building by ID.")
    @ApiResponse(responseCode = "204", description = "Building deleted.")
    @ApiResponse(responseCode = "404", description = "No building found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBuilding(@PathVariable Long id) {
        logger.info("DELETE building with id: {}", id);
        buildingService.deleteBuilding(id);
        logger.debug("Deleted building with id: {}", id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(InvalidEntityException.class)
    public ResponseEntity<String> handleInvalidEntityException(InvalidEntityException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<String> handleEntityNotFoundException(EntityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
}
