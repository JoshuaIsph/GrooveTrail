package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.mappers.ModeConfigMapper;
import at.qe.skeleton.mappers.NetCreateMapper;
import at.qe.skeleton.mappers.NetMapper;
import at.qe.skeleton.model.ModeConfig;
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
    private final NetMapper netMapper;
    private final NetCreateMapper netCreateMapper;
    private final ModeConfigMapper modeConfigMapper;

    @Autowired
    public NetController(
            NetService netService,
            NetMapper netMapper,
            NetCreateMapper netCreateMapper,
            ModeConfigMapper modeConfigMapper) {
        this.netService = netService;
        this.netMapper = netMapper;
        this.netCreateMapper = netCreateMapper;
        this.modeConfigMapper = modeConfigMapper;
    }

    @GetMapping
    public ResponseEntity<List<NetDTO>> getAllNets() {
        List<NetDTO> response = netService.getAllNets().stream()
                .map(netMapper::mapTo)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NetDTO> getNetById(@PathVariable Long id) {
        Net net = netService.getNet(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return ResponseEntity.ok(netMapper.mapTo(net));
    }

    @PostMapping
    public ResponseEntity<NetDTO> createNet(@RequestBody @Valid NetCreateDTO dto) {
        Net net = netCreateMapper.mapFrom(dto);
        net = netService.saveNet(net);
        return ResponseEntity.status(HttpStatus.CREATED).body(netMapper.mapTo(net));
    }

    @PutMapping("/{id}/mode")
    public ResponseEntity<NetDTO> updateModeConfig(@PathVariable Long id, @RequestBody ModeConfigRequestDTO dto) {
        ModeConfig config = modeConfigMapper.mapFromRequest(dto);
        Net updated = netService.updateModeConfig(id, config);
        return ResponseEntity.status(HttpStatus.CREATED).body(netMapper.mapTo(updated));
    }

    @PatchMapping("/{id}/activeMode")
    public ResponseEntity<NetDTO> updateActiveMode(@PathVariable Long id, @RequestBody ModeRequestDTO requested) {
        Net updated = netService.updateActiveMode(id, requested.mode());
        return ResponseEntity.ok(netMapper.mapTo(updated));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NetDTO> updateNet(@PathVariable Long id, @RequestBody @Valid NetDTO dto) {
        Net net = netMapper.mapFrom(dto);
        Net updated = netService.updateNet(id, net);
        return ResponseEntity.ok(netMapper.mapTo(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNet(@PathVariable Long id) {
        netService.deleteNet(id);
        return ResponseEntity.noContent().build();
    }
}
