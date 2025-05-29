package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.mappers.*;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.services.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Net Controller")
@RestController
@RequestMapping("/api/nets")
public class NetController {
    private static final Logger logger = LoggerFactory.getLogger(NetController.class);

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
        logger.info("GET all nets");
        List<NetDTO> response = netService.getAllNets().stream()
                .map(netMapper::mapTo)
                .toList();
        logger.debug("Found {} nets", response.size());
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get net by id", description = "Get net by ID.")
    @ApiResponse(responseCode = "200", description = "The net found.")
    @ApiResponse(responseCode = "404", description = "No net found.")
    @GetMapping("/{id}")
    public ResponseEntity<NetDTO> getNetById(@PathVariable Long id) {
        logger.info("GET net with id: {}", id);
        Net net = netService.getNet(id);
        logger.debug("Found net with id: {}", id);
        return ResponseEntity.ok(netMapper.mapTo(net));
    }

    @Operation(summary = "Get net members by id", description = "Get net members by ID.")
    @ApiResponse(responseCode = "200", description = "The net members found.")
    @ApiResponse(responseCode = "404", description = "No net found.")
    @GetMapping("/{id}/members")
    public ResponseEntity<NetWithMembersDTO> getMembersOfNetById(@PathVariable Long id) {
        logger.info("GET members of net with id: {}", id);
        Net net = netService.getNet(id);
        logger.debug("Found members of net with id: {}", id);
        return ResponseEntity.ok(netMapper.mapToWithMembers(net));
    }

    @Operation(summary = "Create a net", description = "Create a new net.")
    @ApiResponse(responseCode = "201", description = "Net created.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping
    public ResponseEntity<NetDTO> createNet(@RequestBody @Valid NetCreateDTO dto) {
        logger.info("POST create new net with name: {}", dto.name());
        Net net = netCreateMapper.mapFrom(dto);
        net = netService.saveNet(net);
        logger.debug("Created net with id: {}", net.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(netMapper.mapTo(net));
    }

    @Operation(summary = "Update a net", description = "Update an existing net.")
    @ApiResponse(responseCode = "200", description = "Net updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Net not found.")
    @PutMapping("/{id}")
    public ResponseEntity<NetDTO> updateNet(@PathVariable Long id, @RequestBody @Valid NetDTO dto) {
        logger.info("PUT update net with id: {}", id);
        Net net = netMapper.mapFrom(dto);
        Net updated = netService.updateNet(id, net);
        logger.debug("Updated net with id: {}", id);
        return ResponseEntity.ok(netMapper.mapTo(updated));
    }

    @Operation(summary = "Assign a timedPlayback to a net", description = "Assign a timedPlayback to an existing net.")
    @ApiResponse(responseCode = "200", description = "Net updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Net not found.")
    @PostMapping("/{netId}/timedPlaybacks/{timedPlaybackId}")
    public ResponseEntity<NetDTO> assignTimedPlaybackToNet(@PathVariable Long netId, @PathVariable Long timedPlaybackId) {
        logger.info("POST assign timed playback {} to net {}", timedPlaybackId, netId);
        Long configId = netService.getNet(netId).getModeConfig().getId();
        modeConfigService.assignTimedPlayback(configId, timedPlaybackService.getTimedPlayback(timedPlaybackId));
        modeConfigService.assignTimedPlayback(configId, timedPlaybackId);
        logger.debug("Assigned timed playback {} to net {}", timedPlaybackId, netId);
        return ResponseEntity.ok(netMapper.mapTo(netService.getNet(netId)));
    }

    @Operation(summary = "Unassign a timedPlayback from a net", description = "Unassign a timedPlayback from an existing net.")
    @ApiResponse(responseCode = "200", description = "Net updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Net not found.")
    @DeleteMapping("/{netId}/timedPlaybacks/{timedPlaybackId}")
    public ResponseEntity<NetDTO> unassignTimedPlaybackFromNet(@PathVariable Long netId, @PathVariable Long timedPlaybackId) {
        logger.info("DELETE unassign timed playback {} from net {}", timedPlaybackId, netId);
        Long configId = netService.getNet(netId).getModeConfig().getId();
        modeConfigService.unassignTimedPlayback(configId, timedPlaybackService.getTimedPlayback(timedPlaybackId));
        modeConfigService.unassignTimedPlayback(configId, timedPlaybackId);
        logger.debug("Unassigned timed playback {} from net {}", timedPlaybackId, netId);
        return ResponseEntity.ok(netMapper.mapTo(netService.getNet(netId)));
    }

    @Operation(summary = "Add a member to a net", description = "Add a member to a net.")
    @ApiResponse(responseCode = "200", description = "Net updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Net not found.")
    @PostMapping("/{netId}/members/{userId}")
    public ResponseEntity<NetWithMembersDTO> addMemberToNet(@PathVariable Long netId, @PathVariable Long userId) {
        logger.info("POST add member {} to net {}", userId, netId);
        Net updated = netService.addMemberToNet(netId, userId);
        logger.debug("Added member {} to net {}", userId, netId);
        return ResponseEntity.ok(netMapper.mapToWithMembers(updated));
    }

    @Operation(summary = "Remove a member from a net", description = "Remove a member from a net.")
    @ApiResponse(responseCode = "200", description = "Net updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Net not found.")
    @DeleteMapping("/{netId}/members/{userId}")
    public ResponseEntity<NetWithMembersDTO> removeMemberFromNet(@PathVariable Long netId, @PathVariable Long userId) {
        logger.info("DELETE remove member {} from net {}", userId, netId);
        Net updated = netService.removeMemberFromNet(netId, userId);
        logger.debug("Removed member {} from net {}", userId, netId);
        return ResponseEntity.ok(netMapper.mapToWithMembers(updated));
    }

    @Operation(summary = "Delete a net", description = "Delete a net by ID.")
    @ApiResponse(responseCode = "204", description = "Net deleted.")
    @ApiResponse(responseCode = "404", description = "No net found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNet(@PathVariable Long id) {
        logger.info("DELETE net with id: {}", id);
        netService.deleteNet(id);
        logger.debug("Deleted net with id: {}", id);
        return ResponseEntity.noContent().build();
    }

}
