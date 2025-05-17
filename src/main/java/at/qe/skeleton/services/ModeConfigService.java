package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.ModeConfig;
import at.qe.skeleton.model.ModeType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class  ModeConfigService {

    public ModeConfigService() {}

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

    private void validateModeConfig(ModeConfig config) {
        validateCondition(config != null, "ModeConfig must not be null");
        validateCondition(config.getActiveMode() != null, "ActiveMode must not be null");
        validateCondition(config.getEcoTimeout() != null, "EcoTimeout must not be null");
        validateCondition(config.getNightTimeframe() != null, "NightTimeframe must not be null");
        validateCondition(config.getSelectedTimedTimeframe() != null, "SelectedTimedTimeframe must not be null");
    }

    private void validateCondition(boolean condition, String message) {
        if (!condition) {
            throw new InvalidEntityException(message);
        }
    }
}
