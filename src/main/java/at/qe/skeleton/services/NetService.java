package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.NetRepository;
import at.qe.skeleton.security.NetSecurity;
import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN', 'NET_USER')")
@Service
public class NetService {
    private final NetRepository netRepository;
    private final ModeConfigService modeConfigService;
    private final NetSecurity netSecurity;
    private final UserxService userxService;
    private final NotificationService notificationService;

    public NetService(NetRepository netRepository, ModeConfigService modeConfigService, NetSecurity netSecurity,
            UserxService userxService, NotificationService notificationService) {
        this.netRepository = netRepository;
        this.modeConfigService = modeConfigService;
        this.netSecurity = netSecurity;
        this.userxService = userxService;
        this.notificationService = notificationService;
    }

    /**
     * Get a specific net by its ID
     *
     * @param id the net ID
     * @return the net if found
     */
    public Net getNet(long id) {
        Net net = netRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Net with ID " + id + " not found"));
        if (!netSecurity.hasAccessToNet(id)) {
            throw new AccessDeniedException("You are not allowed to access this net");
        }
        return net;
    }

    /**
     * Get all clusters for a specific net
     *
     * @param netId the net ID
     * @return list of clusters belonging to the net
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
    public List<Cluster> getClustersByNet(Long netId) {
        return getNet(netId).getClusters();
    }

    /**
     * Get all nets
     *
     * @return list of all nets accessible by the current user
     */
    public List<Net> getAllNets() {
        return netRepository.findAll().stream()
                .filter(net -> netSecurity.hasAccessToNet(net.getId()))
                .toList();
    }

    /**
     * Save a new net
     *
     * @param net the net to save
     * @return the saved net
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Net saveNet(Net net) {
        if (net == null || net.getModeConfig() == null) {
            throw new InvalidEntityException("Net must not be null");
        }
        if (net.getModeConfig().isEco() == null) {
            net.getModeConfig().setEco(false);
        }
        if (net.getModeConfig().isNightMode() == null) {
            net.getModeConfig().setNightMode(false);
        }
        validateNet(net);
        return netRepository.save(net);
    }

    /**
     * Update a net
     *
     * @param id      the net id to update
     * @param updated the new net data to save
     * @return the saved net
     */
    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN')")
    public Net updateNet(Long id, Net updated) {
        validateNet(updated);
        Net existing = getNet(id);
        existing.setName(updated.getName());
        existing.setDefaultPlaylist(updated.getDefaultPlaylist());
        existing.setCurrentPlaylist(updated.getCurrentPlaylist());
        if (!existing.getModeConfig().equals(updated.getModeConfig())) {
            ModeConfig updatedConfig = modeConfigService.updateModeConfig(existing.getModeConfig(),
                    updated.getModeConfig());
            existing.setModeConfig(updatedConfig);
            notificationService.notifyCluster(updated.getClusters());
        }
        validateNet(existing);
        return netRepository.save(existing);
    }

    /**
     * Update the active mode of a net
     *
     * @param id       the net ID to update the active mode of
     * @param modeType the new active mode to set must be ModeType enum value
     * @return the updated net
     */
    /*
     * public Net updateActiveMode(Long id, String modeType) {
     * Net net = getNet(id);
     * ModeConfig updated = modeConfigService.updateActiveMode(net.getModeConfig(),
     * modeType);
     * net.setModeConfig(updated);
     * return netRepository.save(net);
     * }
     */

    /**
     * Update the mode configuration of a net
     *
     * @param id      the net ID to update the mode configuration of
     * @param updated the new mode configuration to set
     * @return the updated net
     */
    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN')")
    public Net updateModeConfig(Long id, ModeConfig updated) {
        Net net = getNet(id);
        ModeConfig updatedModeConfig = modeConfigService.updateModeConfig(net.getModeConfig(), updated);
        net.setModeConfig(updatedModeConfig);
        return netRepository.save(net);
    }

    /**
     * Add a member to a net
     *
     * @param netId  the net ID to add the member to. The net must exist.
     * @param userId the user ID to add as a member. The user must exist.
     * @return the saved net
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    @Transactional
    public Net addMemberToNet(Long netId, Long userId) {
        Net net = getNet(netId);
        Userx newMember = userxService.loadUser(userId)
                .orElseThrow(() -> new EntityNotFoundException("User with ID " + userId + " not found"));
        Set<Userx> members = net.getMembers();
        members.add(newMember);
        net.setMembers(members);
        return netRepository.save(net);
    }

    /**
     * Remove a member from a net
     *
     * @param netId  the net ID to remove the member from. The net must exist.
     * @param userId the user ID to remove as a member. The user must exist.
     * @return the saved net
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    @Transactional
    public Net removeMemberFromNet(Long netId, Long userId) {
        Net net = getNet(netId);
        Userx memberToRemove = userxService.loadUser(userId)
                .orElseThrow(() -> new EntityNotFoundException("User with ID " + userId + " not found"));
        Set<Userx> members = net.getMembers();
        members.remove(memberToRemove);
        net.setMembers(members);
        return netRepository.save(net);
    }

    /**
     * Delete a net
     *
     * @param id the net ID to delete
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public void deleteNet(Long id) {
        Net net = getNet(id);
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
        validateCondition(net.getModeConfig().isNightMode() != null, "Boolean value for nightmode must not be null");
        validateCondition(net.getModeConfig().isEco() != null, "Boolean value for eco must not be null");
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
