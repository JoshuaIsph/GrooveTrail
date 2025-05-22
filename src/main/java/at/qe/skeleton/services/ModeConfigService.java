package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.ModeConfig;
import at.qe.skeleton.model.TimedPlayback;
import at.qe.skeleton.repositories.ModeConfigRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

@Service
@PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN', 'NET_USER')")
public class ModeConfigService {

    private final ModeConfigRepository modeConfigRepository;
    private final TimedPlaybackService timedPlaybackService;

    public ModeConfigService(ModeConfigRepository modeConfigRepository, TimedPlaybackService timedPlaybackService) {
        this.modeConfigRepository = modeConfigRepository;
        this.timedPlaybackService = timedPlaybackService;
    }

    /**
     * Get specific modeConfig by ID
     * @param id the ID of the modeConfig
     * @return the modeConfig if found
     */
    public ModeConfig getModeConfig(Long id) {
        return modeConfigRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("ModeConfig with ID " + id + " not found"));
    }

    /**
     * Saves a modeConfig
     *
     * @param modeConfig the modeConfig to save
     * @return the saved modeConfig
     */
    public ModeConfig saveModeConfig(ModeConfig modeConfig) {
        validateModeConfig(modeConfig);
        return modeConfigRepository.save(modeConfig);
    }

    /**
     * Join ModeConfigs
     *
     * @param first the important modeConfig settings
     * @param second the modeConfig settings to fill from higher entity
     * @return joined modeConfig
     */
    public ModeConfig joinModeConfigs(ModeConfig first, ModeConfig second) {
        if (first == null || second == null) {
            throw new InvalidEntityException("ModeConfigs cannot be null");
        }
        if (first.getEcoTimeout() == null) {
            first.setEcoTimeout(second.getEcoTimeout());
        }
        if (first.getNightStartTime() == null) {
            first.setNightStartTime(second.getNightStartTime());
        }
        if (first.getNightEndTime() == null) {
            first.setNightEndTime(second.getNightEndTime());
        }
        return first;
    }

    public ModeConfig getEffectiveConfig(ModeConfig config) {
        ModeConfig resolved = new ModeConfig();

        resolved.setId(config.getId());
        resolved.setEcoTimeout(getOrFallback(config, ModeConfig::getEcoTimeout));
        resolved.setEco(getOrFallback(config, ModeConfig::isEco, false));
        resolved.setNightMode(getOrFallback(config, ModeConfig::isNightMode, false));
        resolved.setNightStartTime(getOrFallback(config, ModeConfig::getNightStartTime));
        resolved.setNightEndTime(getOrFallback(config, ModeConfig::getNightEndTime));

        resolved.setAssignedTimedPlaybacks(getMergedTimedPlaybacks(config));

        return resolved;
    }

    private <T> T getOrFallback(ModeConfig config, Function<ModeConfig, T> getter) {
        return getOrFallback(config, getter, null);
    }

    private <T> T getOrFallback(ModeConfig config, Function<ModeConfig, T> getter, T defaultValue) {
        ModeConfig current = config;
        while (current != null) {
            T value = getter.apply(current);
            if (value != null) return value;
            current = current.getParent();
        }
        return defaultValue;
    }

    private List<TimedPlayback> getMergedTimedPlaybacks(ModeConfig config) {
        Set<Long> seenIds = new HashSet<>();
        List<TimedPlayback> merged = new ArrayList<>();

        ModeConfig current = config;
        while (current != null) {
            List<TimedPlayback> playbacks = current.getAssignedTimedPlaybacks();
            if (playbacks != null) {
                for (TimedPlayback playback : playbacks) {
                    if (playback != null && playback.getId() != null && seenIds.add(playback.getId())) {
                        merged.add(playback);
                    }
                }
            }
            current = current.getParent();
        }

        return merged;
    }


    /**
     * Update a ModeConfig
     *
     * @param existing ModeConfig to update
     * @param updated  new ModeConfig data to save
     * @return the updated ModeConfig
     */
    //currently unused method - handle update via the update methods of net/cluster/room service
    public ModeConfig updateModeConfig(ModeConfig existing, ModeConfig updated) {
        validateModeConfig(updated);
        existing.setEcoTimeout(updated.getEcoTimeout());
        existing.setEco(updated.isEco());
        existing.setNightMode(updated.isNightMode());
        existing.setNightStartTime(updated.getNightStartTime());
        existing.setNightEndTime(updated.getNightEndTime());
        existing.setAssignedTimedPlaybacks(new ArrayList<>(updated.getAssignedTimedPlaybacks()));
        validateModeConfig(existing);

        return existing;
    }

    /**
     * Assign TimedPlayback to a ModeConfig
     *
     * @param configId the ID of the ModeConfig
     * @param timedPlaybackId the ID of the TimedPlayback
     */
    public void assignTimedPlayback(Long configId, Long timedPlaybackId) {
        ModeConfig existing = getModeConfig(configId);
        TimedPlayback timedPlayback = timedPlaybackService.getTimedPlayback(timedPlaybackId);
        List<TimedPlayback> assignedTimedPlaybacks = existing.getAssignedTimedPlaybacks();
        if (assignedTimedPlaybacks.contains(timedPlayback)) {
            throw new InvalidEntityException("TimedPlayback with ID " + timedPlayback.getId() + " is already assigned to this ModeConfig");
        }
        assignedTimedPlaybacks.add(timedPlayback);
        existing.setAssignedTimedPlaybacks(assignedTimedPlaybacks);
        saveModeConfig(existing);
    }

    /**
     * Unassign a TimedPlayback from a ModeConfig
     *
     * @param configId the ID of the ModeConfig
     * @param timedPlaybackId the ID of the TimedPlayback
     */
    public void unassignTimedPlayback(Long configId, Long timedPlaybackId) {
        ModeConfig existing = getModeConfig(configId);
        TimedPlayback timedPlayback = timedPlaybackService.getTimedPlayback(timedPlaybackId);
        List<TimedPlayback> assignedTimedPlaybacks = existing.getAssignedTimedPlaybacks();
        if (!assignedTimedPlaybacks.contains(timedPlayback)) {
            throw new InvalidEntityException("TimedPlayback with ID " + timedPlayback.getId() + " is not assigned to this ModeConfig");
        }
        assignedTimedPlaybacks.remove(timedPlayback);
        existing.setAssignedTimedPlaybacks(assignedTimedPlaybacks);
        saveModeConfig(existing);
    }

    /**
     * Validate a ModeConfig
     *
     * @param config the ModeConfig to validate
     */
    private void validateModeConfig(ModeConfig config) {
        validateCondition(config != null, "ModeConfig must not be null");
        validateCondition(!(config.isNightMode() && (config.getNightStartTime() == null)), "Night start time must not be null when Night mode is enabled");
        validateCondition(!(config.isNightMode() && (config.getNightEndTime() == null)), "Night end time must not be null when Night mode is enabled");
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