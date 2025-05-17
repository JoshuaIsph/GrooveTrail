package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.NetRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class  NetService {
    private final NetRepository netRepository;
    private final ModeConfigService modeConfigService;

    public NetService(NetRepository netRepository, ModeConfigService modeConfigService) {
        this.netRepository = netRepository;
        this.modeConfigService = modeConfigService;
    }

    /**
     * Get a specific net by its ID
     *
     * @param id the net ID
     * @return the net if found
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
    public Optional<Net> getNet(long id) {
        return netRepository.findById(id);
    }

    /**
     * Get all nets
     *
     * @return list of all nets
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
    public List<Net> getAllNets() {
        return netRepository.findAll();
    }

    /**
     * Save a new net
     *
     * @param net the net to save
     * @return the saved net
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Net saveNet(Net net) {
        validateNet(net);
        return netRepository.save(net);
    }

    /**
     * Update a net
     *
     * @param id the net id to update
     * @param updated the new net data to save
     * @return the saved net
     */
    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN')")
    public Net updateNet(Long id, Net updated) {
        validateNet(updated);
        Net existing = getNet(id)
                .orElseThrow(() -> new EntityNotFoundException("Net with ID " + id + " not found"));
        existing.setName(updated.getName());
        existing.setModeConfig(updated.getModeConfig());
        validateNet(existing);
        return netRepository.save(existing);
    }

    /**
     * Update the active mode of a net
     *
     * @param id the net ID to update the active mode of
     * @param modeType the new active mode to set must be ModeType enum value
     * @return the updated net
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Net updateActiveMode(Long id, String modeType) {
        Net net = netRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Net with ID " + id + " not found"));
        ModeConfig updated = modeConfigService.updateActiveMode(net.getModeConfig(), modeType);
        net.setModeConfig(updated);
        return netRepository.save(net);
    }

    /**
     * Update the mode configuration of a net
     *
     * @param id the net ID to update the mode configuration of
     * @param updated the new mode configuration to set
     * @return the updated net
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Net updateModeConfig(Long id, ModeConfig updated) {
        Net net = netRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Net with ID " + id + " not found"));
        ModeConfig updatedModeConfig = modeConfigService.updateModeConfig(net.getModeConfig(), updated);
        net.setModeConfig(updatedModeConfig);
        return netRepository.save(net);
    }

    /**
     * Delete a net
     *
     * @param id the net ID to delete
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public void deleteNet(Long id) {
        Net net = netRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Net with ID " + id + " not found"));
        netRepository.delete(net);
    }

    /**
     * Validate a net
     *
     * @param net the net to validate
     */
    private void validateNet(Net net) {
        validateCondition(net != null, "Net must not be null");
        validateCondition(net.getName() != null, "Net name must not be null");
        validateCondition(!net.getName().isEmpty(), "Net name must not be empty");
        validateCondition(net.getModeConfig() != null, "ModeConfig must not be null");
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
