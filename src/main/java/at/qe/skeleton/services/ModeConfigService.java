package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.ModeConfig;
import at.qe.skeleton.model.ModeType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class  ModeConfigService {

    public ModeConfigService() {}

    /**
     * update a ModeConfig
     *
     * @param existing ModeConfig to update
     * @param updated new ModeConfig data to save
     * @return the updated ModeConfig
     */
    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN')")
    public ModeConfig updateModeConfig(ModeConfig existing, ModeConfig updated) {
        validateModeConfig(updated);
        existing.setEcoTimeout(updated.getEcoTimeout());
        existing.setNightTimeframe(updated.getNightTimeframe());
        existing.setSelectedTimedTimeframe(updated.getSelectedTimedTimeframe());
        existing.setActiveMode(updated.getActiveMode());
        validateModeConfig(existing);

        return existing;
    }

    /**
     * update the active mode of a ModeConfig
     *
     * @param config the ModeConfig to update the active mode of
     * @param modeType the new active mode to set
     * @return the updated ModeConfig
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public ModeConfig updateActiveMode(ModeConfig config, String modeType) {
        if (config == null) {
            throw new InvalidEntityException("Net has no mode configuration");
        }
        ModeType mode = ModeType.valueOf(modeType);
        config.setActiveMode(mode);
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
        validateCondition(config.getActiveMode() != null, "ActiveMode must not be null");
        validateCondition(config.getEcoTimeout() != null, "EcoTimeout must not be null");
        validateCondition(config.getNightTimeframe() != null, "NightTimeframe must not be null");
        validateCondition(config.getSelectedTimedTimeframe() != null, "SelectedTimedTimeframe must not be null");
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
