package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.ModeConfig;
import at.qe.skeleton.model.ModeType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class ModeConfigService {

    public ModeConfigService() {
    }

    /**
     * Update a ModeConfig
     *
     * @param existing ModeConfig to update
     * @param updated  new ModeConfig data to save
     * @return the updated ModeConfig
     */
    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN')")
    public ModeConfig updateModeConfig(ModeConfig existing, ModeConfig updated) {
        validateModeConfig(updated);
        existing.setEcoTimeout(updated.getEcoTimeout());
        existing.setEco(updated.isEco());
        existing.setNightMode(updated.isNightMode());
        existing.setTimedPlayback(updated.isTimedPlayback());
        existing.setNightStartTime(updated.getNightStartTime());
        existing.setNightEndTime(updated.getNightEndTime());
        validateModeConfig(existing);

        return existing;
    }

    /**
     * Update the active mode configuration of a ModeConfig
     *
     * @param config   the ModeConfig to update the mode settings of
     * @param modeType the mode type to activate
     * @return the updated ModeConfig
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public ModeConfig enableMode(ModeConfig config, ModeType modeType) {
        if (config == null) {
            throw new InvalidEntityException("No mode configuration available");
        }

        switch (modeType) {
            case ECO -> config.setEco(true);
            case NIGHT -> config.setNightMode(true);
            case TIMED -> config.setTimedPlayback(true);
            case DEFAULT -> {
                config.setEco(false);
                config.setNightMode(false);
                config.setTimedPlayback(false);
                // disable all modes when entering default mode
            }
        }
        validateModeConfig(config);
        return config;
    }

    /**
     * Update the active mode configuration of a ModeConfig
     *
     * @param config   the ModeConfig to update the mode settings of
     * @param modeType the mode type to deactivate
     * @return the updated ModeConfig
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public ModeConfig disableMode(ModeConfig config, ModeType modeType) {
        if (config == null) {
            throw new InvalidEntityException("No mode configuration available");
        }

        switch (modeType) {
            case ECO -> config.setEco(false);
            case NIGHT -> config.setNightMode(false);
            case TIMED -> config.setTimedPlayback(false);
            default -> {
                // Do nothing
            }
        }
        validateModeConfig(config);
        return config;
    }

    /**
     * Set the current mode configuration
     *
     * @param config the ModeConfig to set the modes
     * @return the current mode configuration
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public ModeConfig setModes(ModeConfig config, boolean eco, boolean nightMode, boolean timedPlayback) {
        if (config == null) {
            throw new InvalidEntityException("No mode configuration available");
        }

        config.setEco(eco);
        config.setNightMode(nightMode);
        config.setTimedPlayback(timedPlayback);

        validateModeConfig(config);
        return config;
    }

    /**
     * Validate a ModeConfig
     *
     * @param config the ModeConfig to validate
     */
    private void validateModeConfig(ModeConfig config) {
        validateCondition(config != null, "ModeConfig must not be null");

        // Validate eco mode settings
        if (config.isEco()) {
            validateCondition(config.getEcoTimeout() != null, "EcoTimeout must not be null when Eco mode is enabled");
            validateCondition(config.getEcoTimeout() > 0, "EcoTimeout must be positive when Eco mode is enabled");
        }

        // Validate night mode settings
        if (config.isNightMode()) {
            validateCondition(config.getNightStartTime() != null,
                    "Night start time must not be null when Night mode is enabled");
            validateCondition(config.getNightEndTime() != null,
                    "Night end time must not be null when Night mode is enabled");
        }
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