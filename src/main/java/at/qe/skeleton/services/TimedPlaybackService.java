package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.*;
import at.qe.skeleton.model.TimedPlayback;
import at.qe.skeleton.repositories.TimedPlaybackRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TimedPlaybackService {
    private final TimedPlaybackRepository timedPlaybackRepository;
    private final PlaylistLookupService playlistLookupService;

    public TimedPlaybackService(TimedPlaybackRepository timedPlaybackRepository, PlaylistLookupService playlistLookupService) {
        this.timedPlaybackRepository = timedPlaybackRepository;
        this.playlistLookupService = playlistLookupService;
    }

    /**
     * Get a specific timedPlayback by its ID
     *
     * @param id the timedPlayback ID
     * @return the timedPlayback if found
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
    public TimedPlayback getTimedPlayback(long id) {
        return timedPlaybackRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TimedPlayback with ID " + id + " not found"));
    }

    /**
     * Get all timedPlaybacks
     *
     * @return list of all timedPlaybacks
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
    public List<TimedPlayback> getAllTimedPlaybacks() {
        return timedPlaybackRepository.findAll();
    }

    /**
     * Get timedPlaybacks for a specific net
     *
     * @param netId the net ID
     * @return list of timedPlaybacks for the net
     */
    public List<TimedPlayback> getTimedPlaybacksByNet(long netId) {
        return timedPlaybackRepository.findByNet_id(netId);
    }

    /**
     * save a new timedPlayback
     *
     * @param timedPlayback the timedPlayback to save
     * @return the saved timedPlayback
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public TimedPlayback saveTimedPlayback(TimedPlayback timedPlayback) {
        validateTimedPlayback(timedPlayback);
        return timedPlaybackRepository.save(timedPlayback);
    }

    /**
     * update a timedPlayback
     *
     * @param id               the timedPlayback id to update
     * @param newTimedPlayback the new timedPlayback data to save
     * @return the saved timedPlayback
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public TimedPlayback updateTimedPlayback(Long id, TimedPlayback newTimedPlayback) {
        TimedPlayback current = timedPlaybackRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TimedPlayback not found with id: " + id));
        current.setName(newTimedPlayback.getName());
        current.setStartTime(newTimedPlayback.getStartTime());
        current.setEndTime(newTimedPlayback.getEndTime());
        current.setPlaylist(newTimedPlayback.getPlaylist());
        validateTimedPlayback(current);
        return timedPlaybackRepository.save(current);
    }

    /**
     * delete a timedPlayback
     *
     * @param id the timedPlayback ID to delete
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public void deleteTimedPlayback(Long id) {
        TimedPlayback timedPlayback = timedPlaybackRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TimedPlayback with ID " + id + " not found"));
        timedPlaybackRepository.delete(timedPlayback);
    }

    /**
     * Validate a timedPlayback.
     *
     * @param timedPlayback the timedPlayback to validate
     */
    private void validateTimedPlayback(TimedPlayback timedPlayback) {
        validateCondition(timedPlayback != null, "TimedPlayback must not be null");
        validateCondition(timedPlayback.getName() != null, "TimedPlayback must have a name");
        validateCondition(!timedPlayback.getName().isEmpty(), "TimedPlayback name must not be empty");
        validateCondition(timedPlayback.getStartTime() != null, "TimedPlayback must have start time");
        validateCondition(timedPlayback.getEndTime() != null, "TimedPlayback must have end time");
        validateCondition(timedPlayback.getPlaylist() != null, "TimedPlayback must have a playlistId");
        validateCondition(timedPlayback.getStartTime().isBefore(timedPlayback.getEndTime()),
                "Start time must be before end time");
        playlistLookupService.getPlaylist(timedPlayback.getPlaylist().getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Playlist not found with id: " + timedPlayback.getPlaylist().getId()));
    }

    /**
     * Validate a condition
     *
     * @param condition the condition to validate
     * @param message   the error message to throw if the condition is not met
     */
    private void validateCondition(boolean condition, String message) {
        if (!condition) {
            throw new InvalidEntityException(message);
        }
    }
}
