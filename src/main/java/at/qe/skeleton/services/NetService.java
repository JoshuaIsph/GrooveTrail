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

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
    public Optional<Net> getNet(long id) {
        return netRepository.findById(id);
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
    public List<Net> getAllNets() {
        return netRepository.findAll();
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Net saveNet(Net net) {
        validateNet(net);
        return netRepository.save(net);
    }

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

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Net updateActiveMode(Long id, String modeType) {
        Net net = netRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Net with ID " + id + " not found"));
        ModeConfig updated = modeConfigService.updateActiveMode(net.getModeConfig(), modeType);
        net.setModeConfig(updated);
        return netRepository.save(net);
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Net updateModeConfig(Long id, ModeConfig updated) {
        Net net = netRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Net with ID " + id + " not found"));
        ModeConfig updatedModeConfig = modeConfigService.updateModeConfig(net.getModeConfig(), updated);
        net.setModeConfig(updatedModeConfig);
        return netRepository.save(net);
    }


    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public void deleteNet(Long id) {
        Net net = netRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Net with ID " + id + " not found"));
        netRepository.delete(net);
    }

    private void validateNet(Net net) {
        validateCondition(net != null, "Net must not be null");
        validateCondition(net.getName() != null, "Net name must not be null");
        validateCondition(!net.getName().isEmpty(), "Net name must not be empty");
        validateCondition(net.getModeConfig() != null, "ModeConfig must not be null");
    }

    private void validateCondition(boolean condition, String message) {
        if (!condition) {
            throw new InvalidEntityException(message);
        }
    }
}
