package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.mappers.*;
import at.qe.skeleton.model.Building;
import at.qe.skeleton.services.BuildingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/buildings")
public class BuildingController {

    private final BuildingService buildingService;
    private final BuildingResponseMapper buildingResponseMapper;
    private final BuildingCreateMapper buildingCreateMapper;
    private final BuildingUpdateMapper buildingUpdateMapper;

    @Autowired
    public BuildingController(
            BuildingService playlistService,
            BuildingResponseMapper buildingResponseMapper,
            BuildingCreateMapper buildingCreateMapper,
            BuildingUpdateMapper buildingUpdateMapper
    ) {
        this.buildingService = playlistService;
        this.buildingResponseMapper = buildingResponseMapper;
        this.buildingCreateMapper = buildingCreateMapper;
        this.buildingUpdateMapper = buildingUpdateMapper;
    }

    @Operation(summary = "Get all buildings", description = "Get all existing buildings.")
    @ApiResponse(responseCode = "200", description = "All nets returned.")
    @GetMapping
    public ResponseEntity<List<BuildingResponseDTO>> getAllBuildings() {
        List<BuildingResponseDTO> response = buildingService.getAllBuildings().stream()
                .map(buildingResponseMapper::mapTo)
                .toList();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get building by id", description = "Get building by ID.")
    @ApiResponse(responseCode = "200", description = "The building found.")
    @ApiResponse(responseCode = "404", description = "No building found.")
    @GetMapping("/{id}")
    public ResponseEntity<BuildingResponseDTO> getBuildingById(@PathVariable Long id) {
        Building building = buildingService.getBuilding(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return ResponseEntity.ok(buildingResponseMapper.mapTo(building));
    }

    @Operation(summary = "Create a building", description = "Create a new building.")
    @ApiResponse(responseCode = "201", description = "Building created.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping
    public ResponseEntity<BuildingResponseDTO> createBuilding(@RequestBody @Valid BuildingCreateDTO dto) {
        Building building = buildingCreateMapper.mapFrom(dto);
        building = buildingService.saveBuilding(building);
        return ResponseEntity.status(HttpStatus.CREATED).body(buildingResponseMapper.mapTo(building));
    }

    @Operation(summary = "Add existing room to building", description = "Add existing room to building.")
    @ApiResponse(responseCode = "201", description = "Room added to building.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping("/{id}/rooms/{roomId}")
    public ResponseEntity<BuildingResponseDTO> addRoomToBuilding(
            @PathVariable Long id,
            @PathVariable Long roomId
    ) {
        Building building = buildingService.addRoomToBuilding(id, roomId);
        return ResponseEntity.ok(buildingResponseMapper.mapTo(building));
    }

    @Operation(summary = "Update a building", description = "Update an existing building.")
    @ApiResponse(responseCode = "200", description = "Building updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Building not found.")
    @PutMapping("/{id}")
    public ResponseEntity<BuildingResponseDTO> updateBuilding(@PathVariable Long id, @RequestBody @Valid BuildingCreateDTO dto) {
        Building existing = buildingService.getBuilding(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Net not found"));

        Building updated = buildingUpdateMapper.update(existing, dto);
        updated = buildingService.saveBuilding(updated);

        return ResponseEntity.ok(buildingResponseMapper.mapTo(updated));
    }

    @Operation(summary = "Remove existing room from building", description = "Remove existing room from building.")
    @ApiResponse(responseCode = "201", description = "Room removed from building.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @DeleteMapping("/{id}/rooms/{roomId}")
    public ResponseEntity<BuildingResponseDTO> removeRoomFromBuilding(@PathVariable Long id, @PathVariable Long roomId) {
        Building building = buildingService.removeRoomFromBuilding(id, roomId);
        return ResponseEntity.ok(buildingResponseMapper.mapTo(building));
    }

    @Operation(summary = "Delete a building", description = "Delete a building by ID.")
    @ApiResponse(responseCode = "204", description = "Building deleted.")
    @ApiResponse(responseCode = "404", description = "No building found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBuilding(@PathVariable Long id) {
        buildingService.deleteBuilding(id);
        return ResponseEntity.noContent().build();
    }
}
