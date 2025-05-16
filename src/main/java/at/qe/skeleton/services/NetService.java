package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.ModeConfig;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.repositories.NetRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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
        return netRepository.save(net);
    }

    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN')")
    public Net updateNet(Long id, Net updated) {
        if (updated == null) {
            throw new InvalidEntityException("Net must not be null");
        }
        Net existing = getNet(id)
                .orElseThrow(() -> new EntityNotFoundException("Target net with ID " + id + " not found"));

        existing.setName(updated.getName());
        existing.setModeConfig(updated.getModeConfig());

        return netRepository.save(existing);
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Net updateActiveMode(Long id, String modeType) {
        Net net = netRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Net not found"));
        ModeConfig updated = modeConfigService.updateActiveMode(net.getModeConfig(), modeType);
        net.setModeConfig(updated);
        return netRepository.save(net);
    }

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Net updateModeConfig(Long id, ModeConfig updated) {
        Net net = netRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Net not found"));
        ModeConfig updatedModeConfig = modeConfigService.updateModeConfig(net.getModeConfig(), updated);
        net.setModeConfig(updatedModeConfig);

        return netRepository.save(net);
    }


    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public void deleteNet(Long id) {
        Net net = netRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Net with ID " + id + " not found"));

        netRepository.delete(net);
    }
}
