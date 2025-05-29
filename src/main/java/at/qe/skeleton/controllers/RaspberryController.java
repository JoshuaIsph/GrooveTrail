package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.RaspberrySyncResponseDTO;
import at.qe.skeleton.mappers.RaspberrySyncResponseMapper;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.services.RaspberryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/raspis")
public class RaspberryController {
    private static final Logger logger = LoggerFactory.getLogger(RaspberryController.class);

    private final RaspberryService raspberryService;
    private final RaspberrySyncResponseMapper raspberrySyncMapper;

    @Autowired
    public RaspberryController(
            RaspberryService raspberryService,
            RaspberrySyncResponseMapper raspberrySyncMapper) {
        this.raspberryService = raspberryService;
        this.raspberrySyncMapper = raspberrySyncMapper;
    }

    @Operation(summary = "Get raspberry settings", description = "Get Settings to initialize raspberry pi.")
    @ApiResponse(responseCode = "200", description = "Settings returned.")
    @ApiResponse(responseCode = "404", description = "Raspberry not found.")
    @GetMapping("/{id}/sync")
    public ResponseEntity<RaspberrySyncResponseDTO> getRaspberrySettings(@PathVariable Long id) {
        logger.info("GET raspberry settings for id: {}", id);
        Raspberry raspberry = raspberryService.getRaspberry(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Cluster cluster = raspberry.getCluster();
        logger.debug("Found cluster for raspberry with id {}: {}", id, cluster.getId());
        return ResponseEntity.ok(raspberrySyncMapper.mapTo(cluster));
    }
}