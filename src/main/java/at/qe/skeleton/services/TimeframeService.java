package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.*;
import at.qe.skeleton.model.ModeType;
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

    /**
     * Get a specific timeframe by its ID
     *
     * @param id the timeframe ID
     * @return the timeframe if found
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
    public Optional<Timeframe> getTimeframe(long id) {
        return timeframeRepository.findById(id);
    }

    /**
     * Get all timeframes
     *
     * @return list of all timeframes
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
    public List<Timeframe> getAllTimeframes() {
        return timeframeRepository.findAll();
    }

    /**
     * save a new timeframe
     *
     * @param timeframe the timeframe to save
     * @return the saved timeframe
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Timeframe saveTimeframe(Timeframe timeframe) {
        if (timeframe.getMode() == null) {
            timeframe.setMode(ModeType.TIMED);
        }
        validateTimeframe(timeframe);
        return timeframeRepository.save(timeframe);
    }

    /**
     * update a timeframe
     *
     * @param id the timeframe id to update
     * @param newTimeframe the new timeframe data to save
     * @return the saved timeframe
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Timeframe updateTimeframe(Long id, Timeframe newTimeframe) {
        Timeframe current = timeframeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Timeframe not found with id: " + id));
        current.setMode(newTimeframe.getMode());
        current.setName(newTimeframe.getName());
        current.setStartTime(newTimeframe.getStartTime());
        current.setEndTime(newTimeframe.getEndTime());
        validateTimeframe(current);
        return timeframeRepository.save(current);
    }

    /**
     * delete a timeframe
     *
     * @param id the timeframe ID to delete
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public void deleteTimeframe(Long id) {
        Timeframe timeframe = timeframeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Timeframe with ID " + id + " not found"));
        timeframeRepository.delete(timeframe);
    }

    /**
     * Validate a timeframe.
     *
     * @param timeframe the timeframe to validate
     */
    private void validateTimeframe(Timeframe timeframe) {
        validateCondition(timeframe != null, "Timeframe must not be null");
        validateCondition(timeframe.getName() != null, "Timeframe must have a name");
        validateCondition(!timeframe.getName().isEmpty(), "Timeframe name must not be empty");
        validateCondition(timeframe.getMode() != null, "Timeframe must have a mode");
        validateCondition(timeframe.getStartTime() != null, "Timeframe must have start time");
        validateCondition(timeframe.getEndTime() != null, "Timeframe must have end time");
    }

    /**
     * Validate a condition
     *
     * @param condition the condition to validate
     * @param message the error message to throw if the condition is not met
     */
    private void validateCondition(boolean condition, String message) {
        if (!condition) {
            throw new InvalidEntityException(message);
        }
    }
}
