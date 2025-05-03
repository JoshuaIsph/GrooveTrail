package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.mappers.*;
import at.qe.skeleton.model.Building;
import at.qe.skeleton.services.BuildingService;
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

    @GetMapping
    public ResponseEntity<List<BuildingResponseDTO>> getAllBuildings() {
        List<BuildingResponseDTO> response = buildingService.getAllBuildings().stream()
                .map(buildingResponseMapper::mapTo)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BuildingResponseDTO> getBuildingById(@PathVariable Long id) {
        Building building = buildingService.getBuilding(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return ResponseEntity.ok(buildingResponseMapper.mapTo(building));
    }

    @PostMapping
    public ResponseEntity<BuildingResponseDTO> createBuilding(@RequestBody @Valid BuildingCreateDTO dto) {
        Building building = buildingCreateMapper.mapFrom(dto);
        building = buildingService.saveBuilding(building);
        return ResponseEntity.status(HttpStatus.CREATED).body(buildingResponseMapper.mapTo(building));
    }

    @PostMapping("/{id}/rooms/{roomId}")
    public ResponseEntity<BuildingResponseDTO> addRoomToBuilding(
            @PathVariable Long id,
            @PathVariable Long roomId
    ) {
        Building building = buildingService.addRoomToBuilding(id, roomId);
        return ResponseEntity.ok(buildingResponseMapper.mapTo(building));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BuildingResponseDTO> updateBuilding(@PathVariable Long id, @RequestBody @Valid BuildingCreateDTO dto) {
        Building existing = buildingService.getBuilding(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Net not found"));

        Building updated = buildingUpdateMapper.update(existing, dto);
        updated = buildingService.saveBuilding(updated);

        return ResponseEntity.ok(buildingResponseMapper.mapTo(updated));
    }

    @DeleteMapping("/{id}/rooms/{roomId}")
    public ResponseEntity<BuildingResponseDTO> removeRoomFromBuilding(@PathVariable Long id, @PathVariable Long roomId) {
        Building building = buildingService.removeRoomFromBuilding(id, roomId);
        return ResponseEntity.ok(buildingResponseMapper.mapTo(building));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBuilding(@PathVariable Long id) {
        buildingService.deleteBuilding(id);
        return ResponseEntity.noContent().build();
    }
}
