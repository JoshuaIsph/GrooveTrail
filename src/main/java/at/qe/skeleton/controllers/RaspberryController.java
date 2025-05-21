package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.NetDTO;
import at.qe.skeleton.dtos.RaspberryDTO;
import at.qe.skeleton.dtos.RaspberrySyncResponseDTO;
import at.qe.skeleton.mappers.RaspberryMapper;
import at.qe.skeleton.mappers.RaspberrySyncResponseMapper;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.services.RaspberryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/raspis")
public class RaspberryController {

    private final RaspberryService raspberryService;
    private final RaspberrySyncResponseMapper raspberrySyncMapper;
    private final RaspberryMapper raspberryMapper;

    @Autowired
    public RaspberryController(
            RaspberryService raspberryService,
            RaspberrySyncResponseMapper raspberrySyncMapper, RaspberryMapper raspberryMapper) {
        this.raspberryService = raspberryService;
        this.raspberrySyncMapper = raspberrySyncMapper;
        this.raspberryMapper = raspberryMapper;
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

    @Operation(summary = "Get raspberry settings", description = "Get Settings to initialize raspberry pi.")
    @ApiResponse(responseCode = "200", description = "Settings returned.")
    @ApiResponse(responseCode = "404", description = "Raspberry not found.")
    @GetMapping("/{id}/sync")
    public ResponseEntity<RaspberrySyncResponseDTO> getRaspberrySettings(@PathVariable Long id) {
        Raspberry raspberry = raspberryService.getRaspberry(id);
        Cluster cluster = raspberry.getCluster();
        return ResponseEntity.ok(raspberrySyncMapper.mapTo(cluster));
    }
}