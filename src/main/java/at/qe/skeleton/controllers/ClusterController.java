package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.mappers.ClusterCreateMapper;
import at.qe.skeleton.mappers.ClusterMapper;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.services.ModeConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;

//TODO NO ENPOINT FOR CLUSTER MODE CHANGING YET
@Tag(name = "Cluster Controller")
@RestController
@RequestMapping("/api/clusters")
public class ClusterController {

    private final ClusterService clusterService;
    private final ClusterMapper clusterMapper;
    private final ClusterCreateMapper clusterCreateMapper;
    private final ModeConfigService modeConfigService;

    @Autowired
    public ClusterController(ClusterService clusterService,
                             ClusterMapper clusterMapper,
                             ClusterCreateMapper clusterCreateMapper,
                             ModeConfigService modeConfigService) {
        this.clusterService = clusterService;
        this.clusterMapper = clusterMapper;
        this.clusterCreateMapper = clusterCreateMapper;
        this.modeConfigService = modeConfigService;
    }

    @Operation(summary = "Get all clusters", description = "Get all existing clusters.")
    @ApiResponse(responseCode = "200", description = "All clusters returned.")
    @GetMapping
    public ResponseEntity<List<ClusterDTO>> getAllClusters() {
        List<ClusterDTO> response = clusterService.getAllClusters().stream()
                .map(clusterMapper::mapTo)
                .toList();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get clusters by net", description = "Get clusters filtered by net ID.")
    @ApiResponse(responseCode = "200", description = "Filtered clusters returned.")
    @ApiResponse(responseCode = "404", description = "Net not found.")
    @GetMapping("/by-net/{netId}")
    public ResponseEntity<List<ClusterDTO>> getClustersByNet(
            @Parameter(description = "ID of the net") @PathVariable Long netId) {

        List<ClusterDTO> response = clusterService.getClustersByNet(netId).stream()
                .map(clusterMapper::mapTo)
                .toList();
        return ResponseEntity.ok(response);

    }

    @Operation(summary = "Get a cluster", description = "Get a cluster by ID.")
    @ApiResponse(responseCode = "200", description = "The cluster found.")
    @ApiResponse(responseCode = "404", description = "No cluster found.")
    @GetMapping("/{id}")
    public ResponseEntity<ClusterDTO> getClusterById(
            @Parameter(description = "ID of the cluster") @PathVariable Long id) {
        Cluster cluster = clusterService.getCluster(id);
        return ResponseEntity.ok(clusterMapper.mapTo(cluster));
    }

    @Operation(summary = "Create a cluster", description = "Create a new cluster.")
    @ApiResponse(responseCode = "201", description = "Cluster created.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping
    public ResponseEntity<ClusterDTO> createCluster(@RequestBody @Valid ClusterCreateDTO dto) {

        Cluster cluster = clusterCreateMapper.mapFrom(dto);
        cluster = clusterService.saveCluster(cluster);
        return ResponseEntity.status(HttpStatus.CREATED).body(clusterMapper.mapTo(cluster));

    }

    @Operation(summary = "Update a cluster", description = "Update an existing cluster.")
    @ApiResponse(responseCode = "200", description = "Cluster updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PutMapping("/{id}")
    public ResponseEntity<ClusterDTO> updateCluster(
            @PathVariable Long id,
            @RequestBody @Valid ClusterDTO dto) {

        Cluster cluster = clusterMapper.mapFrom(dto);
        Cluster updated = clusterService.updateCluster(id, cluster);
        return ResponseEntity.ok(clusterMapper.mapTo(updated));

    }

    @Operation(summary = "Assign a timedPlayback to a cluster", description = "Assign a timedPlayback to an existing cluster.")
    @ApiResponse(responseCode = "200", description = "Cluster updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Net not found.")
    @PostMapping("/{clusterId}/timedPlaybacks/{timedPlaybackId}")
    public ResponseEntity<ClusterDTO> assignTimedPlaybackToCluster(@PathVariable Long clusterId, @PathVariable Long timedPlaybackId) {
        Long configId = clusterService.getCluster(clusterId).getModeConfig().getId();
        modeConfigService.assignTimedPlayback(configId, timedPlaybackId);
        return ResponseEntity.ok(clusterMapper.mapTo(clusterService.getCluster(clusterId)));
    }

    @Operation(summary = "Unassign a timedPlayback from a cluster", description = "Unassign a timedPlayback from an existing cluster.")
    @ApiResponse(responseCode = "200", description = "Net updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Net not found.")
    @DeleteMapping("/{clusterId}/timedPlaybacks/{timedPlaybackId}")
    public ResponseEntity<ClusterDTO> unassignTimedPlaybackFromCluster(@PathVariable Long clusterId, @PathVariable Long timedPlaybackId) {
        Long configId = clusterService.getCluster(clusterId).getModeConfig().getId();
        modeConfigService.unassignTimedPlayback(configId, timedPlaybackId);
        return ResponseEntity.ok(clusterMapper.mapTo(clusterService.getCluster(clusterId)));
    }

    @Operation(summary = "Delete a cluster", description = "Delete a cluster by ID.")
    @ApiResponse(responseCode = "204", description = "Cluster deleted.")
    @ApiResponse(responseCode = "404", description = "No cluster found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCluster(
            @Parameter(description = "ID of the cluster") @PathVariable Long id) {

        clusterService.deleteCluster(id);
        return ResponseEntity.noContent().build();

    }

    @Operation(summary = "Move a raspberry between clusters", description = "Move a raspberry from one cluster to another.")
    @ApiResponse(responseCode = "200", description = "Raspberry moved successfully.")
    @ApiResponse(responseCode = "404", description = "Resource not found.")
    @ApiResponse(responseCode = "400", description = "Invalid operation.")
    @PostMapping("/{sourceClusterId}/move-raspberry/{raspberryId}/to/{targetClusterId}")
    public ResponseEntity<ClusterDTO> moveRaspberry(
            @Parameter(description = "Source cluster ID") @PathVariable Long sourceClusterId,
            @Parameter(description = "Target cluster ID") @PathVariable Long targetClusterId,
            @Parameter(description = "Raspberry ID to move") @PathVariable Long raspberryId) {

        Cluster updatedTarget = clusterService.moveRaspberry(sourceClusterId, targetClusterId, raspberryId);
        return ResponseEntity.ok(clusterMapper.mapTo(updatedTarget));

    }

    @Operation(summary = "Merge clusters", description = "Merge one cluster into another, moving all raspberries.")
    @ApiResponse(responseCode = "200", description = "Clusters merged successfully.")
    @ApiResponse(responseCode = "404", description = "Resource not found.")
    @ApiResponse(responseCode = "400", description = "Invalid operation.")
    @PostMapping("/merge")
    public ResponseEntity<ClusterDTO> mergeClusters(
            @Parameter(description = "Source cluster ID (will be deleted)") @RequestParam Long sourceClusterId,
            @Parameter(description = "Target cluster ID (will receive content)") @RequestParam Long targetClusterId,
            @Parameter(description = "Whether to use source playlist") @RequestParam(required = false) Boolean useSourcePlaylist) {

        Cluster updatedTarget = clusterService.mergeClusters(sourceClusterId, targetClusterId, useSourcePlaylist);
        return ResponseEntity.ok(clusterMapper.mapTo(updatedTarget));

    }

    @Operation(summary = "Split cluster", description = "Split a cluster by moving selected raspberries to a new cluster.")
    @ApiResponse(responseCode = "200", description = "Cluster split successfully.")
    @ApiResponse(responseCode = "404", description = "Resource not found.")
    @ApiResponse(responseCode = "400", description = "Invalid operation.")
    @PostMapping("/split")
    public ResponseEntity<ClusterDTO> splitCluster(
            @RequestParam Long sourceClusterId,
            @RequestParam(required = false) Boolean useSourcePlaylist,
            @RequestBody ClusterCreateDTO newClusterDto,
            @RequestParam Set<Long> raspberryIds) {

        boolean useSource = useSourcePlaylist != null ? useSourcePlaylist : true;

        Long playlistId = useSource ? null : newClusterDto.playlistId();

        Cluster newCluster = clusterService.splitCluster(
                sourceClusterId,
                newClusterDto.name(),
                raspberryIds,
                useSource,
                playlistId);

        return ResponseEntity.ok(clusterMapper.mapTo(newCluster));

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