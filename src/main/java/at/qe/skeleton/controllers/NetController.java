package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.mappers.NetCreateMapper;
import at.qe.skeleton.mappers.NetResponseMapper;
import at.qe.skeleton.mappers.NetUpdateMapper;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.services.NetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/nets")
public class NetController {

    private final NetService netService;
    private final NetResponseMapper netResponseMapper;
    private final NetCreateMapper netCreateMapper;
    private final NetUpdateMapper netUpdateMapper;

    @Autowired
    public NetController(
            NetService netService,
            NetResponseMapper netResponseMapper,
            NetCreateMapper netCreateMapper,
            NetUpdateMapper netUpdateMapper
    ) {
        this.netService = netService;
        this.netResponseMapper = netResponseMapper;
        this.netCreateMapper = netCreateMapper;
        this.netUpdateMapper = netUpdateMapper;
    }

    @GetMapping
    public ResponseEntity<List<NetResponseDTO>> getAllNets() {
        List<NetResponseDTO> response = netService.getAllNets().stream()
                .map(netResponseMapper::mapTo)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NetResponseDTO> getNetById(@PathVariable Long id) {
        Net net = netService.getNet(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return ResponseEntity.ok(netResponseMapper.mapTo(net));
    }

    @PostMapping
    public ResponseEntity<NetResponseDTO> createNet(@RequestBody @Valid NetCreateDTO dto) {
        Net net = netCreateMapper.mapFrom(dto);
        net = netService.saveNet(net);
        return ResponseEntity.status(HttpStatus.CREATED).body(netResponseMapper.mapTo(net));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NetResponseDTO> updateNet(@PathVariable Long id, @RequestBody @Valid NetCreateDTO dto) {
        Net existing = netService.getNet(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Net not found"));

        Net updated = netUpdateMapper.update(existing, dto);
        updated = netService.saveNet(updated);

        return ResponseEntity.ok(netResponseMapper.mapTo(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNet(@PathVariable Long id) {
        netService.deleteNet(id);
        return ResponseEntity.noContent().build();
    }
}
