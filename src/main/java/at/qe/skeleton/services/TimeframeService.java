package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.*;
import at.qe.skeleton.model.Timeframe;
import at.qe.skeleton.repositories.TimeframeRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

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
        validateTimeframe(timeframe);
        return timeframeRepository.save(timeframe);
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Timeframe updateTimeframe(Long id, Timeframe newTimeframe) {
        Timeframe current = timeframeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Timeframe not found with id: " + id));
        current.setName(newTimeframe.getName());
        current.setStartTime(newTimeframe.getStartTime());
        current.setEndTime(newTimeframe.getEndTime());
        validateTimeframe(current);
        return timeframeRepository.save(current);
    }


    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public void deleteTimeframe(Long id) {
        Timeframe timeframe = timeframeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Timeframe with ID " + id + " not found"));
        timeframeRepository.delete(timeframe);
    }

    private void validateTimeframe(Timeframe timeframe) {
        validateCondition(timeframe != null, "Timeframe must not be null");
        validateCondition(timeframe.getName() != null, "Timeframe must have a name");
        validateCondition(!timeframe.getName().isEmpty(), "Timeframe name must not be empty");
        validateCondition(timeframe.getStartTime() != null, "Timeframe must have start time");
        validateCondition(timeframe.getEndTime() != null, "Timeframe must have end time");
        validateCondition(timeframe.getStartTime().isBefore(timeframe.getEndTime()), "Start time must be before end time");
    }

    private void validateCondition(boolean condition, String message) {
        if (!condition) {
            throw new InvalidEntityException(message);
        }
    }
}
