package at.qe.skeleton.services;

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

    public NetService(NetRepository netRepository) {
        this.netRepository = netRepository;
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

    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public void deleteNet(Long id) {
        Net net = netRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Net with ID " + id + " not found"));

        netRepository.delete(net);
    }
}
