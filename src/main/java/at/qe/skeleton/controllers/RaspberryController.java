package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.mappers.RaspberryCreateMapper;
import at.qe.skeleton.mappers.RaspberryMapper;
import at.qe.skeleton.mappers.RaspberrySyncMapper;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.services.RaspberryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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
            RaspberrySyncMapper raspberrySyncMapper, RaspberryMapper raspberryMapper,
            RaspberryCreateMapper raspberryCreateMapper) {
        this.raspberryService = raspberryService;
        this.raspberrySyncMapper = raspberrySyncMapper;
        this.raspberryMapper = raspberryMapper;
        this.raspberryCreateMapper = raspberryCreateMapper;
    }

    @Operation(summary = "Get all raspberries", description = "Get all existing raspberries.")
    @ApiResponse(responseCode = "200", description = "All raspberries returned.")
    @GetMapping
    public ResponseEntity<List<RaspberryDTO>> getAllRaspberries() {
        logger.info("GET all raspberries");
        List<RaspberryDTO> response = raspberryService.getAllRaspberries().stream()
                .map(raspberryMapper::mapTo)
                .toList();
        logger.debug("Found {} raspberries", response.size());
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get raspberry by id", description = "Get raspberry by ID.")
    @ApiResponse(responseCode = "200", description = "The net found.")
    @ApiResponse(responseCode = "404", description = "No net found.")
    @GetMapping("/{id}")
    public ResponseEntity<RaspberryDTO> getRaspberryById(@PathVariable Long id) {
        logger.info("GET raspberry with id: {}", id);
        Raspberry raspberry = raspberryService.getRaspberry(id);
        logger.debug("Found raspberry with id: {}", id);
        return ResponseEntity.ok(raspberryMapper.mapTo(raspberry));
    }

    @Operation(summary = "Update a raspberry", description = "Update an existing raspberry.")
    @ApiResponse(responseCode = "200", description = "Raspberry updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Raspberry not found.")
    @PutMapping("/{id}")
    public ResponseEntity<RaspberryDTO> updateRaspberry(@PathVariable Long id, @RequestBody @Valid RaspberryDTO dto) {
        logger.info("Updating raspberry with id: {}", id);
        Raspberry raspberry = raspberryMapper.mapFrom(dto);
        Raspberry updated = raspberryService.updateRaspberry(id, raspberry);
        logger.debug("Updated raspberry with id: {}", id);
        return ResponseEntity.ok(raspberryMapper.mapTo(updated));
    }

    @Operation(summary = "Get raspberry settings", description = "Get Settings to initialize raspberry pi.")
    @ApiResponse(responseCode = "200", description = "Settings returned.")
    @ApiResponse(responseCode = "404", description = "Raspberry not found.")
    @GetMapping("/{id}/sync")
    public ResponseEntity<RaspberrySyncDTO> getRaspberrySettings(@PathVariable Long id) {
        logger.info("GET raspberry settings for id: {}", id);
        Raspberry raspberry = raspberryService.getRaspberry(id);
        logger.debug("Found raspberry with id: {}", id);
        return ResponseEntity.ok(raspberrySyncMapper.mapTo(raspberry));
    }

    @Operation(summary = "Delete a raspberry", description = "Delete a raspberry by ID.")
    @ApiResponse(responseCode = "204", description = "Raspberry deleted.")
    @ApiResponse(responseCode = "404", description = "No raspberry found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRaspberry(@PathVariable Long id) {
        logger.info("Deleting raspberry with id: {}", id);
        raspberryService.deleteRaspberry(id);
        logger.debug("Deleted raspberry with id: {}", id);
        return ResponseEntity.noContent().build();
    }

}