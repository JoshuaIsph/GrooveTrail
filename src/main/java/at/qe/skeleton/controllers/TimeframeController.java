package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.mappers.*;
import at.qe.skeleton.model.Timeframe;
import at.qe.skeleton.services.TimeframeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Tag(name = "Timeframe Controller")
@RestController
@RequestMapping("/api/timeframes")
public class TimeframeController {
    private final TimeframeService timeframeService;
    private final TimeframeMapper timeframeMapper;

    @Autowired
    public TimeframeController(
            TimeframeService timeframeService, TimeframeMapper timeframeMapper) {
        this.timeframeService = timeframeService;
        this.timeframeMapper = timeframeMapper;
    }

    @Operation(summary = "Get all timeframes", description = "Get all existing timeframes.")
    @ApiResponse(responseCode = "200", description = "All timeframes returned.")
    @GetMapping
    public ResponseEntity<List<TimeframeDTO>> getAllTimeframes() {
        List<TimeframeDTO> response = timeframeService.getAllTimeframes().stream()
                .map(timeframeMapper::mapTo)
                .toList();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get timeframe by ID", description = "Get timeframe by ID.")
    @ApiResponse(responseCode = "200", description = "Timeframe returned.")
    @ApiResponse(responseCode = "404", description = "Timeframe not found.")
    @GetMapping("/{id}")
    public ResponseEntity<TimeframeDTO> getTimeframeById(@PathVariable Long id) {
        Timeframe timeframe = timeframeService.getTimeframe(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return ResponseEntity.ok(timeframeMapper.mapTo(timeframe));
    }

    @Operation(summary = "Create a timeframe", description = "Create a new timeframe.")
    @ApiResponse(responseCode = "201", description = "Timeframe created.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping
    public ResponseEntity<TimeframeDTO> createTimeframe(@RequestBody @Valid TimeframeDTO dto) {
        Timeframe timeframe = timeframeMapper.mapFrom(dto);
        timeframe = timeframeService.saveTimeframe(timeframe);
        return ResponseEntity.status(HttpStatus.CREATED).body(timeframeMapper.mapTo(timeframe));
    }

    @Operation(summary = "Update a timeframe", description = "Update an existing timeframe.")
    @ApiResponse(responseCode = "200", description = "Timeframe updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Timeframe not found.")
    @PutMapping("/{id}")
    public ResponseEntity<TimeframeDTO> updateTimeframe(@PathVariable Long id, @RequestBody @Valid TimeframeDTO dto) {
        Timeframe timeframe = timeframeMapper.mapFrom(dto);
        Timeframe updated = timeframeService.updateTimeframe(id, timeframe);
        return ResponseEntity.ok(timeframeMapper.mapTo(updated));
    }

    @Operation(summary = "Delete a timeframe", description = "Delete a timeframe by ID.")
    @ApiResponse(responseCode = "204", description = "Timeframe deleted.")
    @ApiResponse(responseCode = "404", description = "No timeframe found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTimeframe(@PathVariable Long id) {
        timeframeService.deleteTimeframe(id);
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
