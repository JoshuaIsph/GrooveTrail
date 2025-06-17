package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.*;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.model.RefetchActionType;
import at.qe.skeleton.model.RefetchEntityType;
import at.qe.skeleton.model.TimedPlayback;
import at.qe.skeleton.repositories.TimedPlaybackRepository;
import io.micrometer.core.annotation.Timed;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@PreAuthorize("hasAnyAuthority('NET_ADMIN', 'NET_USER')")
public class TimedPlaybackService {
    private final TimedPlaybackRepository timedPlaybackRepository;
    private final PlaylistLookupService playlistLookupService;
    private final NotificationService notificationService;
    private final NetService netService;
    private final ModeConfigService modeConfigService;

    public TimedPlaybackService(TimedPlaybackRepository timedPlaybackRepository,
            PlaylistLookupService playlistLookupService, NotificationService notificationService,
            NetService netService, ModeConfigService modeConfigService) {
        this.modeConfigService = modeConfigService;
        this.timedPlaybackRepository = timedPlaybackRepository;
        this.playlistLookupService = playlistLookupService;
        this.notificationService = notificationService;
        this.netService = netService;
    }

    /**
     * Get a specific timedPlayback by its ID
     *
     * @param id the timedPlayback ID
     * @return the timedPlayback if found
     */
    public TimedPlayback getTimedPlayback(long id) {
        return timedPlaybackRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TimedPlayback with ID " + id + " not found"));
    }

    /**
     * Get all timedPlaybacks
     *
     * @return list of all timedPlaybacks
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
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
     * Get all timedPlaybacks with a specific playlist either as the default playlist or
     * current playlist.
     *
     * @param playlistId the playlist ID
     * @return list of timedPlaybacks having that playlist
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
    public List<TimedPlayback> getTimedPlaybacksByPlaylistId(Long playlistId) {
        return timedPlaybackRepository.findByPlaylistId(playlistId);
    }

    /**
     * save a new timedPlayback
     *
     * @param timedPlayback the timedPlayback to save
     * @return the saved timedPlayback
     */
    public TimedPlayback saveTimedPlayback(TimedPlayback timedPlayback) {
        validateTimedPlayback(timedPlayback);
        TimedPlayback saved = timedPlaybackRepository.save(timedPlayback);
        if (timedPlayback.getId() == null) {
            notificationService.sendNotifications(
                    "created new timed playback \"" + saved.getName() + "\" in net \"" + saved.getNet().getName() + "\"",
                    saved.getNet().getMembers(),
                    RefetchEntityType.TIMED_PLAYBACK,
                    saved.getId(),
                    RefetchActionType.CREATE);
        } else {
            notificationService.sendNotifications(
                    "updated timed playback \"" + saved.getName() + "\" in net \"" + saved.getNet().getName() + "\"",
                    saved.getNet().getMembers(),
                    RefetchEntityType.TIMED_PLAYBACK,
                    saved.getId(),
                    RefetchActionType.UPDATE);
        }
        return saved;
    }

    /**
     * update a timedPlayback
     *
     * @param id               the timedPlayback id to update
     * @param newTimedPlayback the new timedPlayback data to save
     * @return the saved timedPlayback
     */
    public TimedPlayback updateTimedPlayback(Long id, TimedPlayback newTimedPlayback) {
        TimedPlayback current = getTimedPlayback(id);
        current.setNet(newTimedPlayback.getNet());
        current.setName(newTimedPlayback.getName());
        current.setStartTime(newTimedPlayback.getStartTime());
        current.setEndTime(newTimedPlayback.getEndTime());
        current.setPlaylist(newTimedPlayback.getPlaylist());
        TimedPlayback saved = saveTimedPlayback(current);
        notificationService.notifyCluster(netService.getClustersByNet(current.getNet().getId()));
        return saved;
    }

    /**
     * delete a timedPlayback
     *
     * @param id the timedPlayback ID to delete
     */
    public void deleteTimedPlayback(Long id) {
        TimedPlayback timedPlayback = timedPlaybackRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TimedPlayback with ID " + id + " not found"));
        notificationService.notifyCluster(netService.getClustersByNet(timedPlayback.getNet().getId()));
        notificationService.sendNotifications(
                "deleted timed playback \"" + timedPlayback.getName() + "\"",
                timedPlayback.getNet().getMembers(),
                RefetchEntityType.TIMED_PLAYBACK,
                timedPlayback.getId(),
                RefetchActionType.DELETE);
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
        validateCondition(timedPlayback.getNet() != null, "TimedPlayback must have a netId");
        validateCondition(timedPlayback.getStartTime() != timedPlayback.getEndTime(),
                "Start and end time must not be the same");
        playlistLookupService.getPlaylist(timedPlayback.getPlaylist().getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Playlist not found with id: " + timedPlayback.getPlaylist().getId()));
    }

    /**
     * Get all timedPlaybacks for a specific net that aren't assigned to any
     * ModeConfig
     *
     * @param netId the net ID
     * @return list of unassigned timedPlaybacks for the net
     */
    public List<TimedPlayback> getUnassignedTimedPlaybacksByNet(long netId) {
        List<TimedPlayback> allPlaybacksForNet = getTimedPlaybacksByNet(netId);
        Set<Long> assignedPlaybackIds = modeConfigService.getAllAssignedTimedPlaybackIds();

        return allPlaybacksForNet.stream()
                .filter(playback -> !assignedPlaybackIds.contains(playback.getId()))
                .collect(Collectors.toList());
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
