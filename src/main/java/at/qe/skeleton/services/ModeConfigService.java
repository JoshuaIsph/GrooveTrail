package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.ModeConfig;
import at.qe.skeleton.model.ModeType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class  ModeConfigService {

    public ModeConfigService() {
    }


    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN')")
    public ModeConfig updateModeConfig(ModeConfig existing, ModeConfig updated) {
        if (updated == null || existing == null) {
            throw new InvalidEntityException("ModeConfig must not be null");
        }

        existing.setEcoTimeout(updated.getEcoTimeout());
        existing.setNightTimeframe(updated.getNightTimeframe());
        existing.setSelectedTimedTimeframe(updated.getSelectedTimedTimeframe());
        existing.setActiveMode(updated.getActiveMode());

        return existing;
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public ModeConfig updateActiveMode(ModeConfig config, String modeType) {
        if (config == null) {
            throw new InvalidEntityException("Net has no mode configuration");
        }
        ModeType mode = ModeType.valueOf(modeType);
        config.setActiveMode(mode);
        return config;
    }
}
