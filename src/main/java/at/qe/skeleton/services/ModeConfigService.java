package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.ModeConfigRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;

@Service
@PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN', 'NET_USER')")
public class ModeConfigService {

    private final ModeConfigRepository modeConfigRepository;
    private final NotificationService notificationService;

    public ModeConfigService(ModeConfigRepository modeConfigRepository, NotificationService notificationService) {
        this.modeConfigRepository = modeConfigRepository;
        this.notificationService = notificationService;
    }

    /**
     * Get specific modeConfig by ID
     * 
     * @param id the ID of the modeConfig
     * @return the modeConfig if found
     */
    public ModeConfig getModeConfig(Long id) {
        return modeConfigRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("ModeConfig with ID " + id + " not found"));
    }

    /**
     * Get all modeConfigs
     *
     * @return list of all modeConfigs
     */
    public List<ModeConfig> getAllConfigs() {
        return modeConfigRepository.findAll();
    }

    /**
     * Get the name of the owning entity
     *
     * @param modeConfig the modeconfig to get the owner's name of
     * @return the name of the owner of the modeconfig
     */
    public String getOwningEntityName(ModeConfig modeConfig) {
        return modeConfigRepository.findRoomByModeConfig(modeConfig).map(Room::getName)
                .or(() -> modeConfigRepository.findClusterByModeConfig(modeConfig).map(Cluster::getName))
                .or(() -> modeConfigRepository.findNetByModeConfig(modeConfig).map(Net::getName))
                .orElseThrow(() -> new EntityNotFoundException("No owning entity found for modeConfig with ID " + modeConfig.getId()));
    }

    /**
     * Get the net of the owning entity
     *
     * @param modeConfig the modeconfig to get the net of
     * @return the net of the owner of the modeconfig
     */
    public Net getOwningEntityNet(ModeConfig modeConfig) {
        return modeConfigRepository.findRoomByModeConfig(modeConfig).map(room -> room.getBuilding().getNet())
                .or(() -> modeConfigRepository.findClusterByModeConfig(modeConfig).map(Cluster::getNet))
                .or(() -> modeConfigRepository.findNetByModeConfig(modeConfig))
                .orElseThrow(() -> new EntityNotFoundException("No owning entity found for modeConfig with ID " + modeConfig.getId()));
    }

    /**
     * Get the type of the owning entity
     * @param config the modeconfig to get the type of the owner
     * @return the type of the owner
     */
    public RefetchEntityType getOwningEntityType(ModeConfig config) {
        return modeConfigRepository.findRoomByModeConfig(config).map(r -> RefetchEntityType.ROOM)
                .or(() -> modeConfigRepository.findClusterByModeConfig(config).map(c -> RefetchEntityType.CLUSTER))
                .or(() -> modeConfigRepository.findNetByModeConfig(config).map(n -> RefetchEntityType.NET))
                .orElse(null);
    }

    /**
     * Get the id of the owner
     * @param config the modeconfig to get the owner's id
     * @return the id of the owner
     */
    public Long getOwningEntityId(ModeConfig config) {
        return modeConfigRepository.findRoomByModeConfig(config).map(Room::getId)
                .or(() -> modeConfigRepository.findClusterByModeConfig(config).map(Cluster::getId))
                .or(() -> modeConfigRepository.findNetByModeConfig(config).map(Net::getId))
                .orElse(null);
    }



    /**
     * Get all TimedPlaybacks that are assigned to any ModeConfig in the system
     *
     * @return a set of all assigned TimedPlayback IDs
     */
    // temporary for now TODO this sucks ass
    public Set<Long> getAllAssignedTimedPlaybackIds() {
        List<ModeConfig> allConfigs = getAllConfigs();
        Set<Long> assignedTimedPlaybackIds = new HashSet<>();

        for (ModeConfig config : allConfigs) {
            if (config.getAssignedTimedPlaybacks() != null) {
                for (TimedPlayback playback : config.getAssignedTimedPlaybacks()) {
                    if (playback != null && playback.getId() != null) {
                        assignedTimedPlaybackIds.add(playback.getId());
                    }
                }
            }
        }

        return assignedTimedPlaybackIds;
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
     * Get the effective modeconfig for the room (for the raspberry)
     * @param config the config to get the effective modeconfig for
     * @return the effective modeconfig with fallback
     */
    public ModeConfig getEffectiveConfig(ModeConfig config) {
        ModeConfig resolved = new ModeConfig();

        resolved.setId(config.getId());
        resolved.setEcoTimeout(getOrFallback(config, ModeConfig::getEcoTimeout));
        resolved.setEco(getOrFallback(config, ModeConfig::isEco, Boolean.FALSE));
        resolved.setNightMode(getOrFallback(config, ModeConfig::isNightMode, Boolean.FALSE));
        resolved.setNightStartTime(getOrFallback(config, ModeConfig::getNightStartTime));
        resolved.setNightEndTime(getOrFallback(config, ModeConfig::getNightEndTime));

        resolved.setAssignedTimedPlaybacks(getMergedTimedPlaybacks(config));

        return resolved;
    }

    /**
     * Get the modeconfig field or fallback in hierarchy with null as default value
     * @param config the current config
     * @param getter the getter method
     * @return the actual field
     * @param <T> the field
     */
    private <T> T getOrFallback(ModeConfig config, Function<ModeConfig, T> getter) {
        return getOrFallback(config, getter, null);
    }

    /**
     * Get the modeconfig field or fallback in hierarchy
     * @param config the current config
     * @param getter the getter method
     * @return the actual field
     * @param <T> the field
     */
    private <T> T getOrFallback(ModeConfig config, Function<ModeConfig, T> getter, T defaultValue) {
        ModeConfig current = config;
        while (current != null) {
            T value = getter.apply(current);
            if (value != null) {
                return value;
            }
            current = current.getParent();
        }
        return defaultValue;
    }

    /**
     * Get all merged timedPlaybacks of the ModeConfig (including higher in the hierarchy)
     * @param config the modeconfig to start from
     * @return the list of all merged timedPlaybacks
     */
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
     * Toggle the night mode for a ModeConfig
     *
     * @param existing the existing modeConfig
     * @return the updated ModeConfig
     */
    public ModeConfig toggleNightMode(ModeConfig existing) {
        if (existing.isNightMode() == null) {
            existing.setNightStartTime(getOrFallback(existing, ModeConfig::getNightStartTime));
            existing.setNightEndTime(getOrFallback(existing, ModeConfig::getNightEndTime));
            if (existing.getNightStartTime() == null || existing.getNightEndTime() == null) {
                throw new InvalidEntityException("No night start or end time set for ModeConfig or parent ModeConfigs");
            }
            existing.setNightMode(true);
        } else {
            existing.setNightMode(!existing.isNightMode());
        }
        validateModeConfig(existing);
        return modeConfigRepository.save(existing);
    }

    /**
     * Update a ModeConfig
     *
     * @param existing ModeConfig to update
     * @param updated  new ModeConfig data to save
     * @return the updated ModeConfig
     */
    // currently unused method - handle update via the update methods of
    // net/cluster/room service
    public ModeConfig updateModeConfig(ModeConfig existing, ModeConfig updated) {
        existing.setEcoTimeout(updated.getEcoTimeout());
        existing.setEco(updated.isEco());
        existing.setNightMode(updated.isNightMode());
        if (updated.isNightMode() != null && updated.isNightMode()) {
            if (updated.getNightStartTime() == null || updated.getNightEndTime() == null) {
                existing.setNightStartTime(getOrFallback(existing, ModeConfig::getNightStartTime));
                existing.setNightEndTime(getOrFallback(existing, ModeConfig::getNightEndTime));
            } else {
                existing.setNightStartTime(updated.getNightStartTime());
                existing.setNightEndTime(updated.getNightEndTime());
            }
        } else {
            existing.setNightStartTime(updated.getNightStartTime());
            existing.setNightEndTime(updated.getNightEndTime());
        }

        existing.setAssignedTimedPlaybacks(new ArrayList<>(updated.getAssignedTimedPlaybacks()));
        validateModeConfig(existing);

        /*
        notificationService.sendNotifications(
                "updated mode configuration of \"" + getOwningEntityName(existing) + "\"",
                getOwningEntityNet(existing).getMembers(),
                getOwningEntityType(existing),
                existing.getId(),
                RefetchActionType.UPDATE);

         */

        return existing;
    }

    /**
     * Assign TimedPlayback to a ModeConfig
     *
     * @param configId      the ID of the ModeConfig
     * @param timedPlayback the TimedPlayback
     */
    public void assignTimedPlayback(Long configId, TimedPlayback timedPlayback) {
        ModeConfig existing = getModeConfig(configId);
        List<TimedPlayback> assignedTimedPlaybacks = existing.getAssignedTimedPlaybacks();
        if (assignedTimedPlaybacks.contains(timedPlayback)) {
            throw new InvalidEntityException(
                    "TimedPlayback with ID " + timedPlayback.getId() + " is already assigned to this ModeConfig");
        }
        assignedTimedPlaybacks.add(timedPlayback);
        existing.setAssignedTimedPlaybacks(assignedTimedPlaybacks);
        notificationService.notifyCluster(timedPlayback.getNet().getClusters());
        notificationService.sendNotifications(
                "assigned timed playback \"" + timedPlayback.getName() + "\" to \"" + getOwningEntityName(existing) + "\"",
                getOwningEntityNet(existing).getMembers(),
                getOwningEntityType(existing),
                getOwningEntityId(existing),
                RefetchActionType.UPDATE);
        saveModeConfig(existing);
    }

    /**
     * Unassign a TimedPlayback from a ModeConfig
     *
     * @param configId      the ID of the ModeConfig
     * @param timedPlayback the TimedPlayback
     */
    public void unassignTimedPlayback(Long configId, TimedPlayback timedPlayback) {
        ModeConfig existing = getModeConfig(configId);
        List<TimedPlayback> assignedTimedPlaybacks = existing.getAssignedTimedPlaybacks();
        if (!assignedTimedPlaybacks.contains(timedPlayback)) {
            throw new InvalidEntityException(
                    "TimedPlayback with ID " + timedPlayback.getId() + " is not assigned to this ModeConfig");
        }
        assignedTimedPlaybacks.remove(timedPlayback);
        existing.setAssignedTimedPlaybacks(assignedTimedPlaybacks);
        notificationService.notifyCluster(timedPlayback.getNet().getClusters());
        notificationService.sendNotifications(
                "unassigned timed playback \"" + timedPlayback.getName() + "\" from \"" + getOwningEntityName(existing) + "\"",
                getOwningEntityNet(existing).getMembers(),
                getOwningEntityType(existing),
                getOwningEntityId(existing),
                RefetchActionType.UPDATE);
        saveModeConfig(existing);
    }

    /**
     * Validate a ModeConfig
     *
     * @param config the ModeConfig to validate
     */
    private void validateModeConfig(ModeConfig config) {
        validateCondition(config != null, "ModeConfig must not be null");
        validateCondition(!(config.isNightMode() != null && config.isNightMode() && (config.getNightStartTime() == null)),
                "Night start time must not be null when Night mode is enabled");
        validateCondition(!(config.isNightMode() != null && config.isNightMode() && (config.getNightEndTime() == null)),
                "Night end time must not be null when Night mode is enabled");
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