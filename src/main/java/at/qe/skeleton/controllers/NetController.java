package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.*;
import at.qe.skeleton.mappers.*;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.services.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Net Controller")
@RestController
@RequestMapping("/api/nets")
public class NetController {

    private final NetService netService;
    private final NetMapper netMapper;
    private final NetCreateMapper netCreateMapper;
    private final ModeConfigService modeConfigService;
    private final TimedPlaybackService timedPlaybackService;

    @Autowired
    public NetController(
            NetService netService,
            NetMapper netMapper,
            NetCreateMapper netCreateMapper,
            ModeConfigService modeConfigService,
            TimedPlaybackService timedPlaybackService) {
        this.netService = netService;
        this.netMapper = netMapper;
        this.netCreateMapper = netCreateMapper;
        this.modeConfigService = modeConfigService;
        this.timedPlaybackService = timedPlaybackService;
    }

    @Operation(summary = "Get all nets", description = "Get all existing nets.")
    @ApiResponse(responseCode = "200", description = "All nets returned.")
    @GetMapping
    public ResponseEntity<List<NetDTO>> getAllNets() {
        List<NetDTO> response = netService.getAllNets().stream()
                .map(netMapper::mapTo)
                .toList();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get net by id", description = "Get net by ID.")
    @ApiResponse(responseCode = "200", description = "The net found.")
    @ApiResponse(responseCode = "404", description = "No net found.")
    @GetMapping("/{id}")
    public ResponseEntity<NetDTO> getNetById(@PathVariable Long id) {
        Net net = netService.getNet(id);
        return ResponseEntity.ok(netMapper.mapTo(net));
    }

    @Operation(summary = "Get net members by id", description = "Get net members by ID.")
    @ApiResponse(responseCode = "200", description = "The net members found.")
    @ApiResponse(responseCode = "404", description = "No net found.")
    @GetMapping("/{id}/members")
    public ResponseEntity<NetWithMembersDTO> getMembersOfNetById(@PathVariable Long id) {
        Net net = netService.getNet(id);
        return ResponseEntity.ok(netMapper.mapToWithMembers(net));
    }

    @Operation(summary = "Create a net", description = "Create a new net.")
    @ApiResponse(responseCode = "201", description = "Net created.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping
    public ResponseEntity<NetDTO> createNet(@RequestBody @Valid NetCreateDTO dto) {
        Net net = netCreateMapper.mapFrom(dto);
        net = netService.saveNet(net);
        return ResponseEntity.status(HttpStatus.CREATED).body(netMapper.mapTo(net));
    }

    @Operation(summary = "Update a net", description = "Update an existing net.")
    @ApiResponse(responseCode = "200", description = "Net updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Net not found.")
    @PutMapping("/{id}")
    public ResponseEntity<NetDTO> updateNet(@PathVariable Long id, @RequestBody @Valid NetDTO dto) {
        Net net = netMapper.mapFrom(dto);
        Net updated = netService.updateNet(id, net);
        return ResponseEntity.ok(netMapper.mapTo(updated));
    }

    @Operation(summary = "Assign a timedPlayback to a net", description = "Assign a timedPlayback to an existing net.")
    @ApiResponse(responseCode = "200", description = "Net updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Net not found.")
    @PostMapping("/{netId}/timedPlaybacks/{timedPlaybackId}")
    public ResponseEntity<NetDTO> assignTimedPlaybackToNet(@PathVariable Long netId, @PathVariable Long timedPlaybackId) {
        Long configId = netService.getNet(netId).getModeConfig().getId();
        modeConfigService.assignTimedPlayback(configId, timedPlaybackService.getTimedPlayback(timedPlaybackId));
        return ResponseEntity.ok(netMapper.mapTo(netService.getNet(netId)));
    }

    @Operation(summary = "Unassign a timedPlayback from a net", description = "Unassign a timedPlayback from an existing net.")
    @ApiResponse(responseCode = "200", description = "Net updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Net not found.")
    @DeleteMapping("/{netId}/timedPlaybacks/{timedPlaybackId}")
    public ResponseEntity<NetDTO> unassignTimedPlaybackFromNet(@PathVariable Long netId, @PathVariable Long timedPlaybackId) {
        Long configId = netService.getNet(netId).getModeConfig().getId();
        modeConfigService.unassignTimedPlayback(configId, timedPlaybackService.getTimedPlayback(timedPlaybackId));
        return ResponseEntity.ok(netMapper.mapTo(netService.getNet(netId)));
    }

    @Operation(summary = "Add a member to a net", description = "Add a member to a net.")
    @ApiResponse(responseCode = "200", description = "Net updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Net not found.")
    @PostMapping("/{netId}/members/{userId}")
    public ResponseEntity<NetWithMembersDTO> addMemberToNet(@PathVariable Long netId, @PathVariable Long userId) {
        Net updated = netService.addMemberToNet(netId, userId);
        return ResponseEntity.ok(netMapper.mapToWithMembers(updated));
    }

    @Operation(summary = "Remove a member from a net", description = "Remove a member from a net.")
    @ApiResponse(responseCode = "200", description = "Net updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Net not found.")
    @DeleteMapping("/{netId}/members/{userId}")
    public ResponseEntity<NetWithMembersDTO> removeMemberFromNet(@PathVariable Long netId, @PathVariable Long userId) {
        Net updated = netService.removeMemberFromNet(netId, userId);
        return ResponseEntity.ok(netMapper.mapToWithMembers(updated));
    }

    @Operation(summary = "Delete a net", description = "Delete a net by ID.")
    @ApiResponse(responseCode = "204", description = "Net deleted.")
    @ApiResponse(responseCode = "404", description = "No net found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNet(@PathVariable Long id) {
        netService.deleteNet(id);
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
