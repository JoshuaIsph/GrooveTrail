package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.mappers.*;
import at.qe.skeleton.model.TimedPlayback;
import at.qe.skeleton.services.TimedPlaybackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Tag(name = "TimedPlayback Controller")
@RestController
@RequestMapping("/api/timedPlaybacks")
public class TimedPlaybackController {
private static final Logger logger = LoggerFactory.getLogger(TimedPlaybackController.class);
    private final TimedPlaybackService timedPlaybackService;
    private final TimedPlaybackMapper timedPlaybackMapper;
    private final TimedPlaybackCreateMapper timedPlaybackCreateMapper;

    @Autowired
    public TimedPlaybackController(
            TimedPlaybackService timedPlaybackService, TimedPlaybackMapper timedPlaybackMapper,
            TimedPlaybackCreateMapper timedPlaybackCreateMapper) {
        this.timedPlaybackCreateMapper = timedPlaybackCreateMapper;
        this.timedPlaybackService = timedPlaybackService;
        this.timedPlaybackMapper = timedPlaybackMapper;
    }

    @Operation(summary = "Get all timedPlaybacks", description = "Get all existing timedPlaybacks.")
    @ApiResponse(responseCode = "200", description = "All timedPlaybacks returned.")
    @GetMapping
    public ResponseEntity<List<TimedPlaybackDTO>> getAllTimedPlaybacks() {
        logger.info("GET all timedPlaybacks");
        List<TimedPlaybackDTO> response = timedPlaybackService.getAllTimedPlaybacks().stream()
                .map(timedPlaybackMapper::mapTo)
                .toList();
        logger.debug("Found {} timedPlaybacks", response.size());
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get timedPlayback by ID", description = "Get timedPlayback by ID.")
    @ApiResponse(responseCode = "200", description = "TimedPlayback returned.")
    @ApiResponse(responseCode = "404", description = "TimedPlayback not found.")
    @GetMapping("/{id}")
    public ResponseEntity<TimedPlaybackDTO> getTimedPlaybackById(@PathVariable Long id) {
        logger.info("GET timedPlayback by ID: {}", id);
        TimedPlayback timedPlayback = timedPlaybackService.getTimedPlayback(id);
        logger.debug("Found timedPlayback: {}", timedPlayback);
        return ResponseEntity.ok(timedPlaybackMapper.mapTo(timedPlayback));
    }

    @Operation(summary = "Get timedPlayback of a net", description = "Get timedPlayback of a net.")
    @ApiResponse(responseCode = "200", description = "All timedPlaybacks from the net returned.")
    @GetMapping("/by-net/{netId}")
    public ResponseEntity<List<TimedPlaybackDTO>> getTimedPlaybackByNet(@PathVariable Long netId) {
        List<TimedPlaybackDTO> timedPlaybackDTOs = timedPlaybackService.getTimedPlaybacksByNet(netId).stream()
                .map(timedPlaybackMapper::mapTo)
                .toList();
        return ResponseEntity.ok(timedPlaybackDTOs);
    }

    @Operation(summary = "Create a timedPlayback", description = "Create a new timedPlayback.")
    @ApiResponse(responseCode = "201", description = "TimedPlayback created.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping
    public ResponseEntity<TimedPlaybackDTO> createTimedPlayback(@RequestBody @Valid TimedPlaybackCreateDTO dto) {
        logger.info("Post creating a new timedPlayback with data: {}", dto);
        TimedPlayback timedPlayback = timedPlaybackCreateMapper.mapFrom(dto);
        timedPlayback = timedPlaybackService.saveTimedPlayback(timedPlayback);
        logger.debug("Created timedPlayback: {}", timedPlayback);
        return ResponseEntity.status(HttpStatus.CREATED).body(timedPlaybackMapper.mapTo(timedPlayback));
    }

    @Operation(summary = "Update a timedPlayback", description = "Update an existing timedPlayback.")
    @ApiResponse(responseCode = "200", description = "TimedPlayback updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "TimedPlayback not found.")
    @PutMapping("/{id}")
    public ResponseEntity<TimedPlaybackDTO> updateTimedPlayback(@PathVariable Long id,
            @RequestBody @Valid TimedPlaybackDTO dto) {
        logger.info("PUT updating timedPlayback with ID: {}", id);
        TimedPlayback timedPlayback = timedPlaybackMapper.mapFrom(dto);
        TimedPlayback updated = timedPlaybackService.updateTimedPlayback(id, timedPlayback);
        logger.debug("Updated timedPlayback: {}", updated);
        return ResponseEntity.ok(timedPlaybackMapper.mapTo(updated));
    }

    @Operation(summary = "Delete a timedPlayback", description = "Delete a timedPlayback by ID.")
    @ApiResponse(responseCode = "204", description = "TimedPlayback deleted.")
    @ApiResponse(responseCode = "404", description = "No timedPlayback found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTimedPlayback(@PathVariable Long id) {
        logger.info("DELETE timedPlayback with ID: {}", id);
        timedPlaybackService.deleteTimedPlayback(id);
        logger.debug("Deleted timedPlayback with ID: {}", id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get unassigned timedPlaybacks of a net", description = "Get timedPlaybacks of a net that are not assigned to any ModeConfig.")
    @ApiResponse(responseCode = "200", description = "All unassigned timedPlaybacks from the net returned.")
    @GetMapping("/unassigned/by-net/{netId}")
    public ResponseEntity<List<TimedPlaybackDTO>> getUnassignedTimedPlaybacksByNet(@PathVariable Long netId) {
        List<TimedPlaybackDTO> timedPlaybackDTOs = timedPlaybackService.getUnassignedTimedPlaybacksByNet(netId)
                .stream()
                .map(timedPlaybackMapper::mapTo)
                .toList();
        return ResponseEntity.ok(timedPlaybackDTOs);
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
