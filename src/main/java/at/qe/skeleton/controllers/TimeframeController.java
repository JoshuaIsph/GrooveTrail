package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.mappers.*;
import at.qe.skeleton.model.Timeframe;
import at.qe.skeleton.services.TimeframeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/timeframes")
public class TimeframeController {


    private final TimeframeService timeframeService;
    private final TimeframeMapper timeframeMapper;

    @Autowired
    public TimeframeController(
            TimeframeService timeframeService, TimeframeMapper timeframeMapper) {
        this.timeframeService = timeframeService;
        this.timeframeMapper = timeframeMapper;
    }

    @GetMapping
    public ResponseEntity<List<TimeframeDTO>> getAllTimeframes() {
        List<TimeframeDTO> response = timeframeService.getAllTimeframes().stream()
                .map(timeframeMapper::mapTo)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TimeframeDTO> getTimeframeById(@PathVariable Long id) {
        Timeframe timeframe = timeframeService.getTimeframe(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return ResponseEntity.ok(timeframeMapper.mapTo(timeframe));
    }

    @PostMapping
    public ResponseEntity<TimeframeDTO> createTimeframe(@RequestBody @Valid TimeframeDTO dto) {
        Timeframe timeframe = timeframeMapper.mapFrom(dto);
        timeframe = timeframeService.saveTimeframe(timeframe);
        return ResponseEntity.status(HttpStatus.CREATED).body(timeframeMapper.mapTo(timeframe));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TimeframeDTO> updateTimeframe(@PathVariable Long id, @RequestBody @Valid TimeframeDTO dto) {
        Timeframe timeframe = timeframeMapper.mapFrom(dto);
        Timeframe updated = timeframeService.updateTimeframe(id, timeframe);
        return ResponseEntity.ok(timeframeMapper.mapTo(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTimeframe(@PathVariable Long id) {
        timeframeService.deleteTimeframe(id);
        return ResponseEntity.noContent().build();
    }
}
