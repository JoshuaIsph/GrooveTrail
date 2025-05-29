package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@RestController
@RequestMapping("/api/sensorStations")
public class SensorStationController {
    private static final Logger logger = LoggerFactory.getLogger(SensorStationController.class);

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
        logger.info("GET all SensorStations");
        List<SensorStation> stations = sensorStationService.getAllSensorStations();
        List<SensorStationDTO> response = stations.stream()
                .map(sensorStationMapper::mapTo)
                .toList();
        logger.debug("Found {} SensorStations", response.size());
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get SensorStations by Raspberry id", description = "Get SensorStations by Raspberry id.")
    @ApiResponse(responseCode = "200", description = "Filtered SensorStations returned.")
    @GetMapping("/by-raspberry/{raspberryId}")
    public ResponseEntity<List<SensorStationDTO>> getSensorStationsByRaspberry(@Parameter(description = "ID of the Raspberry") @PathVariable Long raspberryId) {
        logger.info("GET SensorStations by Raspberry ID: {}", raspberryId);
        List<SensorStation> stations = raspberryService.getSensorStationsByRaspberry(raspberryId);
        logger.debug("Found {} SensorStations for Raspberry ID: {}", stations.size(), raspberryId);
        return ResponseEntity.ok(stations.stream().map(sensorStationMapper::mapTo).toList());
    }

    @Operation(summary = "Get a SensorStation by id", description = "Get a SensorStation by id.")
    @ApiResponse(responseCode = "200", description = "SensorStation found.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "SensorStation not found.")
    @GetMapping("/{id}")
    public ResponseEntity<SensorStationDTO> getSensorStation(@PathVariable Long id) {
        logger.info("GET SensorStation with ID: {}", id);
        SensorStation station = sensorStationService.getSensorStation(id);
        logger.debug("Found SensorStation with ID: {}", id);
        return ResponseEntity.ok(sensorStationMapper.mapTo(station));
    }

    @Operation(summary = "Create a SensorStation", description = "Create a new SensorStation.")
    @ApiResponse(responseCode = "201", description = "SensorStation created.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping
    public ResponseEntity<SensorStationDTO> createSensorStation(@RequestBody @Valid SensorStationCreateDTO dto) {
        logger.info("POST creating SensorStation with data: {}", dto);
        SensorStation station = sensorStationCreateMapper.mapFrom(dto);
        station = sensorStationService.saveSensorStation(station);
        logger.debug("Created SensorStation with ID: {}", station.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(sensorStationMapper.mapTo(station));
    }

    @Operation(summary = "Update a SensorStation", description = "Update an existing SensorStation.")
    @ApiResponse(responseCode = "200", description = "SensorStation updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "SensorStation not found.")
    @PutMapping("/{id}")
    public ResponseEntity<SensorStationDTO> updateSensorStation(@PathVariable Long id, @RequestBody @Valid SensorStationDTO dto) {
        logger.info("PUT updating SensorStation with ID: {}", id);
        SensorStation updated = sensorStationService.updateSensorStation(id, sensorStationMapper.mapFrom(dto));
        logger.debug("Updated SensorStation with ID: {}", id);
        return ResponseEntity.ok(sensorStationMapper.mapTo(updated));
    }

    @Operation(summary = "Delete a SensorStation", description = "Delete a SensorStation by ID.")
    @ApiResponse(responseCode = "204", description = "SensorStation deleted.")
    @ApiResponse(responseCode = "404", description = "No room found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSensorStation(@PathVariable Long id) {
        logger.info("DELETE SensorStation with ID: {}", id);
        sensorStationService.deleteSensorStation(id);
        logger.debug("Deleted SensorStation with ID: {}", id);
        return ResponseEntity.noContent().build();
    }

}