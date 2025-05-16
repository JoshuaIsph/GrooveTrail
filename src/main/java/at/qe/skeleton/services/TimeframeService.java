package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.ModeConfig;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.model.Timeframe;
import at.qe.skeleton.repositories.NetRepository;
import at.qe.skeleton.repositories.TimeframeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class  TimeframeService {
    private final TimeframeRepository timeframeRepository;

    public TimeframeService(TimeframeRepository timeframeRepository) {
        this.timeframeRepository = timeframeRepository;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
    public Optional<Timeframe> getTimeframe(long id) {
        return timeframeRepository.findById(id);
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
    public List<Timeframe> getAllTimeframes() {
        return timeframeRepository.findAll();
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Timeframe saveTimeframe(Timeframe timeframe) {
        return timeframeRepository.save(timeframe);
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Timeframe updateTimeframe(Long id, Timeframe newTimeframe) {
        Timeframe current = timeframeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Timeframe not found with id: " + id));
        current.setName(newTimeframe.getName());
        current.setStartTime(newTimeframe.getStartTime());
        current.setEndTime(newTimeframe.getEndTime());
        return timeframeRepository.save(current);
    }


    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public void deleteTimeframe(Long id) {
        Timeframe timeframe = timeframeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Net with ID " + id + " not found"));

        timeframeRepository.delete(timeframe);
    }
}
