package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.mappers.RaspberryCreateMapper;
import at.qe.skeleton.mappers.RaspberryMapper;
import at.qe.skeleton.mappers.RaspberrySyncMapper;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.services.RaspberryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/raspberries")
public class RaspberryController {
    private static final Logger logger = LoggerFactory.getLogger(RaspberryController.class);

    private final RaspberryService raspberryService;
    private final RaspberrySyncMapper raspberrySyncMapper;
    private final RaspberryMapper raspberryMapper;
    private final RaspberryCreateMapper raspberryCreateMapper;

    @Autowired
    public RaspberryController(
            RaspberryService raspberryService,
            RaspberrySyncMapper raspberrySyncMapper, RaspberryMapper raspberryMapper, RaspberryCreateMapper raspberryCreateMapper) {
        this.raspberryService = raspberryService;
        this.raspberrySyncMapper = raspberrySyncMapper;
        this.raspberryMapper = raspberryMapper;
        this.raspberryCreateMapper = raspberryCreateMapper;
    }

    @Operation(summary = "Get all raspberries", description = "Get all existing raspberries.")
    @ApiResponse(responseCode = "200", description = "All raspberries returned.")
    @GetMapping
    public ResponseEntity<List<RaspberryDTO>> getAllRaspberries() {
        List<RaspberryDTO> response = raspberryService.getAllRaspberries().stream()
                .map(raspberryMapper::mapTo)
                .toList();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get raspberry by id", description = "Get raspberry by ID.")
    @ApiResponse(responseCode = "200", description = "The net found.")
    @ApiResponse(responseCode = "404", description = "No net found.")
    @GetMapping("/{id}")
    public ResponseEntity<RaspberryDTO> getRaspberryById(@PathVariable Long id) {
        Raspberry raspberry = raspberryService.getRaspberry(id);
        return ResponseEntity.ok(raspberryMapper.mapTo(raspberry));
    }

    @Operation(summary = "Update a raspberry", description = "Update an existing raspberry.")
    @ApiResponse(responseCode = "200", description = "Raspberry updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Raspberry not found.")
    @PutMapping("/{id}")
    public ResponseEntity<RaspberryDTO> updateRaspberry(@PathVariable Long id, @RequestBody @Valid RaspberryDTO dto) {
        Raspberry raspberry = raspberryMapper.mapFrom(dto);
        Raspberry updated = raspberryService.updateRaspberry(id, raspberry);
        return ResponseEntity.ok(raspberryMapper.mapTo(updated));
    }

    @Operation(summary = "Get raspberry settings", description = "Get Settings to initialize raspberry pi.")
    @ApiResponse(responseCode = "200", description = "Settings returned.")
    @ApiResponse(responseCode = "404", description = "Raspberry not found.")
    @GetMapping("/{id}/sync")
    public ResponseEntity<RaspberrySyncDTO> getRaspberrySettings(@PathVariable Long id) {
        Raspberry raspberry = raspberryService.getRaspberry(id);
        return ResponseEntity.ok(raspberrySyncMapper.mapTo(raspberry));
    }

    @Operation(summary = "Delete a raspberry", description = "Delete a raspberry by ID.")
    @ApiResponse(responseCode = "204", description = "Raspberry deleted.")
    @ApiResponse(responseCode = "404", description = "No raspberry found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRaspberry(@PathVariable Long id) {
        raspberryService.deleteRaspberry(id);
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