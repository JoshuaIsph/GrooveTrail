package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.mappers.*;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.ModeConfig;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.services.*;
import at.qe.skeleton.services.ClusterService;
import at.qe.skeleton.services.ModeConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;
import java.util.Set;

@Tag(name = "Cluster Controller")
@RestController
@RequestMapping("/api/clusters")
public class ClusterController {
    private static final Logger logger = LoggerFactory.getLogger(ClusterController.class);

    private final ClusterService clusterService;
    private final ClusterMapper clusterMapper;
    private final ClusterCreateMapper clusterCreateMapper;
    private final ModeConfigService modeConfigService;
    private final ModeConfigMapper modeConfigMapper;
    private final RaspberryCreateMapper raspberryCreateMapper;
    private final RaspberryService raspberryService;
    private final RaspberryMapper raspberryMapper;
    private final NetService netService;
    private final TimedPlaybackService timedPlaybackService;

    @Autowired
    public ClusterController(ClusterService clusterService,
                             ClusterMapper clusterMapper,
                             ClusterCreateMapper clusterCreateMapper,
                             ModeConfigService modeConfigService,
                             ModeConfigMapper modeConfigMapper, RaspberryCreateMapper raspberryCreateMapper, RaspberryService raspberryService, RaspberryMapper raspberryMapper, NetService netService, TimedPlaybackService timedPlaybackService) {
        this.modeConfigMapper = modeConfigMapper;
        this.clusterService = clusterService;
        this.clusterMapper = clusterMapper;
        this.clusterCreateMapper = clusterCreateMapper;
        this.modeConfigService = modeConfigService;
        this.raspberryCreateMapper = raspberryCreateMapper;
        this.raspberryService = raspberryService;
        this.raspberryMapper = raspberryMapper;
        this.netService = netService;
        this.timedPlaybackService = timedPlaybackService;
    }

    @Operation(summary = "Get all clusters", description = "Get all existing clusters.")
    @ApiResponse(responseCode = "200", description = "All clusters returned.")
    @GetMapping
    public ResponseEntity<List<ClusterDTO>> getAllClusters() {
        logger.info("GET all clusters");
        List<ClusterDTO> response = clusterService.getAllClusters().stream()
                .map(clusterMapper::mapTo)
                .toList();
        logger.debug("Found {} clusters", response.size());
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get clusters by net", description = "Get clusters filtered by net ID.")
    @ApiResponse(responseCode = "200", description = "Filtered clusters returned.")
    @ApiResponse(responseCode = "404", description = "Net not found.")
    @GetMapping("/by-net/{netId}")
    public ResponseEntity<List<ClusterDTO>> getClustersByNet(
            @Parameter(description = "ID of the net") @PathVariable Long netId) {
        logger.info("GET clusters by net ID: {}", netId);
        List<ClusterDTO> response = netService.getClustersByNet(netId).stream()
                .map(clusterMapper::mapTo)
                .toList();
        logger.debug("Found {} clusters for net ID: {}", response.size(), netId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get a cluster", description = "Get a cluster by ID.")
    @ApiResponse(responseCode = "200", description = "The cluster found.")
    @ApiResponse(responseCode = "404", description = "No cluster found.")
    @GetMapping("/{id}")
    public ResponseEntity<ClusterDTO> getClusterById(
            @Parameter(description = "ID of the cluster") @PathVariable Long id) {
        logger.info("GET cluster with id: {}", id);
        Cluster cluster = clusterService.getCluster(id);
        logger.debug("Found cluster with id: {}", id);
        return ResponseEntity.ok(clusterMapper.mapTo(cluster));
    }

    @Operation(summary = "Get raspberries by cluster", description = "Get raspberries by cluster.")
    @ApiResponse(responseCode = "200", description = "All raspberries in cluster.")
    @ApiResponse(responseCode = "404", description = "No cluster found.")
    @GetMapping("/{id}/raspberries")
    public ResponseEntity<List<RaspberryDTO>> getAllRaspberriesByCluster(
            @Parameter(description = "ID of the cluster") @PathVariable Long id) {
        logger.info("GET all raspberries in cluster with id: {}", id);
        List<Raspberry> raspberries = clusterService.getRaspberriesByClusterId(id);
        logger.debug("Found {} raspberries in cluster with id: {}", raspberries.size(), id);
        return ResponseEntity.ok(raspberries.stream().map(raspberryMapper::mapTo).toList());
    }

    @Operation(summary = "Create a cluster", description = "Create a new cluster.")
    @ApiResponse(responseCode = "201", description = "Cluster created.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping
    public ResponseEntity<ClusterDTO> createCluster(@RequestBody @Valid ClusterCreateDTO dto) {
        logger.info("POST create new cluster with name: {}", dto.name());
        Cluster cluster = clusterCreateMapper.mapFrom(dto);
        cluster = clusterService.saveCluster(cluster);
        logger.debug("Created cluster with id: {}", cluster.getId());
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
        logger.info("PUT update cluster with id: {}", id);
        Cluster cluster = clusterMapper.mapFrom(dto);
        Cluster updated = clusterService.updateCluster(id, cluster);
        logger.debug("Updated cluster with id: {}", id);
        return ResponseEntity.ok(clusterMapper.mapTo(updated));

    }

    @Operation(summary = "Add a new raspberry to a cluster", description = "Add a new raspberry to a cluster.")
    @ApiResponse(responseCode = "201", description = "New raspberry added.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @PostMapping("/{clusterId}/raspberries")
    public ResponseEntity<RaspberryDTO> addNewRaspberryToCluster(@PathVariable Long clusterId, @RequestBody @Valid RaspberryCreateDTO dto) {
        logger.info("POST add new raspberry to cluster with id: {}", clusterId);
        Raspberry raspberry = raspberryCreateMapper.mapFrom(dto);
        raspberry.setCluster(clusterService.getCluster(clusterId));
        Raspberry saved = raspberryService.saveRaspberry(raspberry);
        logger.debug("Added new raspberry with id: {} to cluster with id: {}", saved.getId(), clusterId);
        return ResponseEntity.status(HttpStatus.CREATED).body(raspberryMapper.mapTo(saved));
    }

    @Operation(summary = "Assign a timedPlayback to a cluster", description = "Assign a timedPlayback to an existing cluster.")
    @ApiResponse(responseCode = "200", description = "Cluster updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Net not found.")
    @PostMapping("/{clusterId}/timedPlaybacks/{timedPlaybackId}")
    public ResponseEntity<ClusterDTO> assignTimedPlaybackToCluster(@PathVariable Long clusterId,
            @PathVariable Long timedPlaybackId) {
        logger.info("POST assign timed playback {} to cluster {}", timedPlaybackId, clusterId);
        Long configId = clusterService.getCluster(clusterId).getModeConfig().getId();
        modeConfigService.assignTimedPlayback(configId, timedPlaybackService.getTimedPlayback(timedPlaybackId));
        logger.debug("Assigned timed playback {} to cluster {}", timedPlaybackId, clusterId);
        return ResponseEntity.ok(clusterMapper.mapTo(clusterService.getCluster(clusterId)));
    }

    @Operation(summary = "Unassign a timedPlayback from a cluster", description = "Unassign a timedPlayback from an existing cluster.")
    @ApiResponse(responseCode = "200", description = "Net updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Net not found.")
    @DeleteMapping("/{clusterId}/timedPlaybacks/{timedPlaybackId}")
    public ResponseEntity<ClusterDTO> unassignTimedPlaybackFromCluster(@PathVariable Long clusterId,
            @PathVariable Long timedPlaybackId) {
        logger.info("DELETE unassign timed playback {} from cluster {}", timedPlaybackId, clusterId);
        Long configId = clusterService.getCluster(clusterId).getModeConfig().getId();
        modeConfigService.unassignTimedPlayback(configId, timedPlaybackService.getTimedPlayback(timedPlaybackId));
        logger.debug("Unassigned timed playback {} from cluster {}", timedPlaybackId, clusterId);
        return ResponseEntity.ok(clusterMapper.mapTo(clusterService.getCluster(clusterId)));
    }

    @Operation(summary = "Delete a cluster", description = "Delete a cluster by ID.")
    @ApiResponse(responseCode = "204", description = "Cluster deleted.")
    @ApiResponse(responseCode = "404", description = "No cluster found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCluster(
            @Parameter(description = "ID of the cluster") @PathVariable Long id) {
        logger.info("DELETE cluster with id: {}", id);
        clusterService.deleteCluster(id);
        logger.debug("Deleted cluster with id: {}", id);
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
        logger.info("POST move raspberry {} from cluster {} to cluster {}", raspberryId, sourceClusterId, targetClusterId);
        Cluster updatedTarget = clusterService.moveRaspberry(sourceClusterId, targetClusterId, raspberryId);
        logger.debug("Moved raspberry {} from cluster {} to cluster {}", raspberryId, sourceClusterId, targetClusterId);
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
        logger.info("POST merge clusters: source {} into target {}, use source playlist: {}",
                sourceClusterId, targetClusterId, useSourcePlaylist);
        Cluster updatedTarget = clusterService.mergeClusters(sourceClusterId, targetClusterId, useSourcePlaylist);
        logger.debug("Merged clusters: source {} into target {}", sourceClusterId, targetClusterId);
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
        logger.info("POST split cluster {} into new cluster '{}' with {} raspberries",
                sourceClusterId, newClusterDto.name(), raspberryIds.size());

        boolean useSource = useSourcePlaylist != null ? useSourcePlaylist : true;
        Long playlistId = useSource ? null : newClusterDto.playlistId();

        Cluster newCluster = clusterService.splitCluster(
                sourceClusterId,
                newClusterDto.name(),
                raspberryIds,
                useSource,
                playlistId);

        logger.debug("Split cluster {} into new cluster with id: {}", sourceClusterId, newCluster.getId());
        return ResponseEntity.ok(clusterMapper.mapTo(newCluster));
    }

    //TODO either stick wit updateClusterModeConfig and remove the fine granular update functios or vice versa;
    // not both. Depending on required control on acces authorization on different mode changes
    @Operation(summary = "Update cluster mode configuration", description = "Update the mode configuration of an existing cluster.")
    @ApiResponse(responseCode = "200", description = "Cluster mode configuration updated.")
    @ApiResponse(responseCode = "400", description = "Invalid input.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PutMapping("/{clusterId}/mode-config")
    public ResponseEntity<ClusterDTO> updateClusterModeConfig(
            @PathVariable Long clusterId,
            @RequestBody @Valid ModeConfigDTO modeConfigDTO) {
        logger.info("PUT update mode config for cluster {}", clusterId);
        ModeConfig modeConfig = modeConfigService.getModeConfig(modeConfigMapper.mapFrom(modeConfigDTO).getId());
        Cluster updatedCluster = clusterService.updateModeConfig(clusterId, modeConfig);
        logger.debug("Updated mode config for cluster {}", clusterId);
        return ResponseEntity.ok(clusterMapper.mapTo(updatedCluster));
    }

    @Operation(summary = "Enable eco mode for a cluster", description = "Enable eco mode for a cluster with a specified timeout.")
    @ApiResponse(responseCode = "200", description = "Eco mode enabled.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PostMapping("/{clusterId}/mode/eco") // for now timeout is required as param also not sure
    public ResponseEntity<ClusterDTO> enableEcoMode(
            @PathVariable Long clusterId,
            @RequestParam(required = true) Integer timeout) {
        logger.info("POST enable eco mode for cluster {} with timeout {}", clusterId, timeout);

        Cluster cluster = clusterService.getCluster(clusterId);
        ModeConfig modeConfig = cluster.getModeConfig();

        // Create a copy of the mode config with eco mode enabled
        ModeConfig updatedConfig = new ModeConfig();
        updatedConfig.setEco(true);
        updatedConfig.setEcoTimeout(timeout);
        updatedConfig.setNightMode(modeConfig.isNightMode());
        updatedConfig.setNightStartTime(modeConfig.getNightStartTime());
        updatedConfig.setNightEndTime(modeConfig.getNightEndTime());
        updatedConfig.setAssignedTimedPlaybacks(modeConfig.getAssignedTimedPlaybacks());

        Cluster updatedCluster = clusterService.updateModeConfig(clusterId, updatedConfig);
        logger.debug("Enabled eco mode for cluster {} with timeout {}", clusterId, timeout);
        return ResponseEntity.ok(clusterMapper.mapTo(updatedCluster));
    }

    @Operation(summary = "Disable eco mode for a cluster", description = "Disable eco mode for a cluster.")
    @ApiResponse(responseCode = "200", description = "Eco mode disabled.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @DeleteMapping("/{clusterId}/mode/eco")
    public ResponseEntity<ClusterDTO> disableEcoMode(@PathVariable Long clusterId) {
        logger.info("DELETE disable eco mode for cluster {}", clusterId);

        Cluster cluster = clusterService.getCluster(clusterId);
        ModeConfig modeConfig = cluster.getModeConfig();

        // Create a copy of the mode config with eco mode disabled
        ModeConfig updatedConfig = new ModeConfig();
        updatedConfig.setEco(false);
        updatedConfig.setEcoTimeout(modeConfig.getEcoTimeout());
        updatedConfig.setNightMode(modeConfig.isNightMode());
        updatedConfig.setNightStartTime(modeConfig.getNightStartTime());
        updatedConfig.setNightEndTime(modeConfig.getNightEndTime());
        updatedConfig.setAssignedTimedPlaybacks(modeConfig.getAssignedTimedPlaybacks());

        Cluster updatedCluster = clusterService.updateModeConfig(clusterId, updatedConfig);
        logger.debug("Disabled eco mode for cluster {}", clusterId);
        return ResponseEntity.ok(clusterMapper.mapTo(updatedCluster));
    }

    @Operation(summary = "Enable night mode for a cluster", description = "Enable night mode for a cluster with specified start and end times.")
    @ApiResponse(responseCode = "200", description = "Night mode enabled.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @PostMapping("/{clusterId}/mode/night") // here aswell params required for now
    public ResponseEntity<ClusterDTO> enableNightMode(
            @PathVariable Long clusterId,
            @RequestParam(required = true) String startTime,
            @RequestParam(required = true) String endTime) {
        logger.info("POST enable night mode for cluster {} with start time {} and end time {}",
                clusterId, startTime, endTime);

        Cluster cluster = clusterService.getCluster(clusterId);
        ModeConfig modeConfig = cluster.getModeConfig();

        // Create a copy of the mode config with night mode enabled
        ModeConfig updatedConfig = new ModeConfig();
        updatedConfig.setEco(modeConfig.isEco());
        updatedConfig.setEcoTimeout(modeConfig.getEcoTimeout());
        updatedConfig.setNightMode(true);

        // Parse time parameters if provided
        LocalTime nightStart = startTime != null ? LocalTime.parse(startTime) : modeConfig.getNightStartTime();
        LocalTime nightEnd = endTime != null ? LocalTime.parse(endTime) : modeConfig.getNightEndTime();

        updatedConfig.setNightStartTime(nightStart);
        updatedConfig.setNightEndTime(nightEnd);
        updatedConfig.setAssignedTimedPlaybacks(modeConfig.getAssignedTimedPlaybacks());

        Cluster updatedCluster = clusterService.updateModeConfig(clusterId, updatedConfig);
        logger.debug("Enabled night mode for cluster {} with start time {} and end time {}",
                clusterId, nightStart, nightEnd);
        return ResponseEntity.ok(clusterMapper.mapTo(updatedCluster));
    }

    @Operation(summary = "Disable night mode for a cluster", description = "Disable night mode for a cluster.")
    @ApiResponse(responseCode = "200", description = "Night mode disabled.")
    @ApiResponse(responseCode = "404", description = "Cluster not found.")
    @DeleteMapping("/{clusterId}/mode/night")
    public ResponseEntity<ClusterDTO> disableNightMode(@PathVariable Long clusterId) {
        logger.info("DELETE disable night mode for cluster {}", clusterId);

        Cluster cluster = clusterService.getCluster(clusterId);
        ModeConfig modeConfig = cluster.getModeConfig();

        // Create a copy of the mode config with night mode disabled
        ModeConfig updatedConfig = new ModeConfig();
        updatedConfig.setEco(modeConfig.isEco());
        updatedConfig.setEcoTimeout(modeConfig.getEcoTimeout());
        updatedConfig.setNightMode(false);
        updatedConfig.setNightStartTime(modeConfig.getNightStartTime());
        updatedConfig.setNightEndTime(modeConfig.getNightEndTime());
        updatedConfig.setAssignedTimedPlaybacks(modeConfig.getAssignedTimedPlaybacks());

        Cluster updatedCluster = clusterService.updateModeConfig(clusterId, updatedConfig);
        logger.debug("Disabled night mode for cluster {}", clusterId);
        return ResponseEntity.ok(clusterMapper.mapTo(updatedCluster));
    }


}
