package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.mappers.ClusterCreateMapper;
import at.qe.skeleton.mappers.ClusterMapper;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    @Autowired
    public ClusterController(ClusterService clusterService,
                             ClusterMapper clusterMapper,
                             ClusterCreateMapper clusterCreateMapper) {
        this.clusterService = clusterService;
        this.clusterMapper = clusterMapper;
        this.clusterCreateMapper = clusterCreateMapper;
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
        try {
            List<ClusterDTO> response = clusterService.getClustersByNet(netId).stream()
                    .map(clusterMapper::mapTo)
                    .toList();
            return ResponseEntity.ok(response);
        } catch (EntityNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @Operation(summary = "Get a cluster", description = "Get a cluster by ID.")
    @ApiResponse(responseCode = "200", description = "The cluster found.")
    @ApiResponse(responseCode = "404", description = "No cluster found.")
    @GetMapping("/{id}")
    public ResponseEntity<ClusterDTO> getClusterById(
            @Parameter(description = "ID of the cluster") @PathVariable Long id) {
        Cluster cluster = clusterService.getCluster(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cluster not found"));
        return ResponseEntity.ok(clusterMapper.mapTo(cluster));
    }

    @Operation(summary = "Create a cluster", description = "Create a new cluster.")
    @ApiResponse(responseCode = "201", description = "Cluster created.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping
    public ResponseEntity<ClusterDTO> createCluster(@RequestBody @Valid ClusterCreateDTO dto) {
        try {
            Cluster cluster = clusterCreateMapper.mapFrom(dto);
            cluster = clusterService.saveCluster(cluster);
            return ResponseEntity.status(HttpStatus.CREATED).body(clusterMapper.mapTo(cluster));
        } catch (EntityNotFoundException | InvalidEntityException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "Update a cluster", description = "Update an existing cluster.")
    @ApiResponse(responseCode = "200", description = "Cluster updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PutMapping
    public ResponseEntity<ClusterDTO> updateCluster(
            @RequestBody @Valid ClusterDTO dto) {
        try {
            Cluster cluster = clusterMapper.mapFrom(dto);
            Cluster updated = clusterService.updateCluster(cluster.getId(), cluster);
            return ResponseEntity.ok(clusterMapper.mapTo(updated));
        } catch (EntityNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (InvalidEntityException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "Delete a cluster", description = "Delete a cluster by ID.")
    @ApiResponse(responseCode = "204", description = "Cluster deleted.")
    @ApiResponse(responseCode = "404", description = "No cluster found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCluster(
            @Parameter(description = "ID of the cluster") @PathVariable Long id) {
        try {
            clusterService.deleteCluster(id);
            return ResponseEntity.noContent().build();
        } catch (InvalidEntityException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @Operation(summary = "Move a raspberry between clusters",
            description = "Move a raspberry from one cluster to another.")
    @ApiResponse(responseCode = "200", description = "Raspberry moved successfully.")
    @ApiResponse(responseCode = "404", description = "Resource not found.")
    @ApiResponse(responseCode = "400", description = "Invalid operation.")
    @PostMapping("/{sourceClusterId}/move-raspberry/{raspberryId}/to/{targetClusterId}")
    public ResponseEntity<ClusterDTO> moveRaspberry(
            @Parameter(description = "Source cluster ID") @PathVariable Long sourceClusterId,
            @Parameter(description = "Target cluster ID") @PathVariable Long targetClusterId,
            @Parameter(description = "Raspberry ID to move") @PathVariable Long raspberryId) {
        try {
            Cluster updatedTarget = clusterService.moveRaspberry(sourceClusterId, targetClusterId, raspberryId);
            return ResponseEntity.ok(clusterMapper.mapTo(updatedTarget));
        } catch (EntityNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (InvalidEntityException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "Merge clusters",
            description = "Merge one cluster into another, moving all raspberries.")
    @ApiResponse(responseCode = "200", description = "Clusters merged successfully.")
    @ApiResponse(responseCode = "404", description = "Resource not found.")
    @ApiResponse(responseCode = "400", description = "Invalid operation.")
    @PostMapping("/merge")
    public ResponseEntity<ClusterDTO> mergeClusters(
            @Parameter(description = "Source cluster ID (will be deleted)")
            @RequestParam Long sourceClusterId,
            @Parameter(description = "Target cluster ID (will receive content)")
            @RequestParam Long targetClusterId,
            @Parameter(description = "Whether to use source playlist")
            @RequestParam(required = false) Boolean useSourcePlaylist) {
        try {
            Cluster updatedTarget = clusterService.mergeClusters(sourceClusterId, targetClusterId, useSourcePlaylist);
            return ResponseEntity.ok(clusterMapper.mapTo(updatedTarget));
        } catch (EntityNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (InvalidEntityException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "Split cluster",
            description = "Split a cluster by moving selected raspberries to a new cluster.")
    @ApiResponse(responseCode = "200", description = "Cluster split successfully.")
    @ApiResponse(responseCode = "404", description = "Resource not found.")
    @ApiResponse(responseCode = "400", description = "Invalid operation.")
    @PostMapping("/split")
    public ResponseEntity<ClusterDTO> splitCluster(@RequestBody Map<String, Object> request) {
        try {
            Long sourceClusterId = Long.valueOf(request.get("sourceClusterId").toString());
            String newClusterName = request.get("newClusterName").toString();
            @SuppressWarnings("unchecked")
            Set<Long> raspberryIds = (Set<Long>) request.get("raspberryIds");
            Boolean useSourcePlaylist = Boolean.valueOf(request.get("useSourcePlaylist").toString());
            Long playlistId = request.containsKey("playlistId") ?
                    Long.valueOf(request.get("playlistId").toString()) : null;

            Cluster newCluster = clusterService.splitCluster(
                    sourceClusterId, newClusterName, raspberryIds, useSourcePlaylist, playlistId);
            return ResponseEntity.ok(clusterMapper.mapTo(newCluster));
        } catch (EntityNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (InvalidEntityException | ClassCastException | NullPointerException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @ExceptionHandler(InvalidEntityException.class)
    public ResponseEntity<String> handleInvalidEntityException(InvalidEntityException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}