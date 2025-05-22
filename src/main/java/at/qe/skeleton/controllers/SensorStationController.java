package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.*;
import at.qe.skeleton.mappers.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.RaspberryService;
import at.qe.skeleton.services.SensorStationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sensorStations")
public class SensorStationController {

    private final SensorStationMapper sensorStationMapper;
    private final SensorStationService sensorStationService;
    private final SensorStationCreateMapper sensorStationCreateMapper;
    private final RaspberryService raspberryService;

    public SensorStationController(SensorStationMapper sensorStationMapper, SensorStationService sensorStationService, SensorStationCreateMapper sensorStationCreateMapper, RaspberryService raspberryService) {
        this.sensorStationMapper = sensorStationMapper;
        this.sensorStationService = sensorStationService;
        this.sensorStationCreateMapper = sensorStationCreateMapper;
        this.raspberryService = raspberryService;
    }

    @Operation(summary = "Get all SensorStations", description = "Get all SensorStations.")
    @ApiResponse(responseCode = "200", description = "All existing SensorStations.")
    @GetMapping()
    public ResponseEntity<List<SensorStationDTO>> getAllSensorStations() {
        List<SensorStation> stations = sensorStationService.getAllSensorStations();
        List<SensorStationDTO> response = stations.stream()
                .map(sensorStationMapper::mapTo)
                .toList();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get SensorStations by Raspberry id", description = "Get SensorStations by Raspberry id.")
    @ApiResponse(responseCode = "200", description = "Filtered SensorStations returned.")
    @GetMapping("/by-raspberry/{raspberryId}")
    public ResponseEntity<List<SensorStationDTO>> getSensorStationsByRaspberry(@Parameter(description = "ID of the Raspberry") @PathVariable Long raspberryId) {
        List<SensorStation> stations = raspberryService.getSensorStationsByRaspberry(raspberryId);
        return ResponseEntity.ok(stations.stream().map(sensorStationMapper::mapTo).toList());
    }

    @Operation(summary = "Get a SensorStation by id", description = "Get a SensorStation by id.")
    @ApiResponse(responseCode = "200", description = "SensorStation found.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "SensorStation not found.")
    @GetMapping("/{id}")
    public ResponseEntity<SensorStationDTO> getSensorStation(@PathVariable Long id) {
        SensorStation station = sensorStationService.getSensorStation(id);
        return ResponseEntity.ok(sensorStationMapper.mapTo(station));
    }

    @Operation(summary = "Create a SensorStation", description = "Create a new SensorStation.")
    @ApiResponse(responseCode = "201", description = "SensorStation created.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping
    public ResponseEntity<SensorStationDTO> createSensorStation(@RequestBody @Valid SensorStationCreateDTO dto) {
        SensorStation station = sensorStationCreateMapper.mapFrom(dto);
        station = sensorStationService.saveSensorStation(station);
        return ResponseEntity.status(HttpStatus.CREATED).body(sensorStationMapper.mapTo(station));
    }

    @Operation(summary = "Update a SensorStation", description = "Update an existing SensorStation.")
    @ApiResponse(responseCode = "200", description = "SensorStation updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "SensorStation not found.")
    @PutMapping("/{id}")
    public ResponseEntity<SensorStationDTO> updateSensorStation(@PathVariable Long id, @RequestBody @Valid SensorStationDTO dto) {
        SensorStation updated = sensorStationService.updateSensorStation(id, sensorStationMapper.mapFrom(dto));
        return ResponseEntity.ok(sensorStationMapper.mapTo(updated));
    }

    @Operation(summary = "Delete a SensorStation", description = "Delete a SensorStation by ID.")
    @ApiResponse(responseCode = "204", description = "SensorStation deleted.")
    @ApiResponse(responseCode = "404", description = "No room found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSensorStation(@PathVariable Long id) {
        sensorStationService.deleteSensorStation(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(InvalidEntityException.class)
    public ResponseEntity<String> handleInvalidEntityException(InvalidEntityException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(at.qe.skeleton.exceptions.EntityNotFoundException.class)
    public ResponseEntity<String> handleEntityNotFoundException(EntityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
}