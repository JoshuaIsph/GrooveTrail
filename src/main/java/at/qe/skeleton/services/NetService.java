package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.*;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.NetRepository;
import at.qe.skeleton.security.NetSecurity;
import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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
    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN', 'NET_USER')")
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
     * Get all nets with a specific playlist either as the default playlist or
     * current playlist.
     *
     * @param playlistId the playlist ID
     * @return list of nets having that playlist
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_ADMIN')")
    public List<Net> getNetsByPlaylistId(Long playlistId) {
        return netRepository.findByDefaultPlaylistIdOrCurrentPlaylistId(playlistId, playlistId);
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
     * Update the playback state of the net
     * @param netId the id of the net
     */
    @PreAuthorize("isAuthenticated()")
    public void updateIsPlaying(Long netId, Boolean isPlaying) {
        Net net = getNet(netId);
        net.setIsPlaying(isPlaying);
        netRepository.save(net);
    }

    /**
     * Update the current playlist of the net
     * @param netId the id of the net
     */
    @PreAuthorize("isAuthenticated()")
    public void updateCurrentPlaylist(Long netId, Playlist playlist) {
        Net net = getNet(netId);
        net.setCurrentPlaylist(playlist);
        netRepository.save(net);
    }

    /**
     * Update the current songId of the net
     * @param clusterId the id of the net
     */
    @PreAuthorize("isAuthenticated()")
    public void updateCurrentSong(Long clusterId, Long songId) {
        Net net = getNet(clusterId);
        net.setCurrentSongId(songId);
        netRepository.save(net);
    }

    /**
     * Update the current start time stamp of the net
     * @param netId the id of the net
     */
    @PreAuthorize("isAuthenticated()")
    public void updateStartTimeStamp(Long netId, LocalDateTime startTimeStamp) {
        Net net = getNet(netId);
        net.setStartTimeStamp(startTimeStamp);
        netRepository.save(net);
    }

    /**
     * Update the current stop time stamp of the net
     * @param netId the id of the net
     */
    @PreAuthorize("isAuthenticated()")
    public void updateStopTimeStamp(Long netId, LocalDateTime endTimeStamp) {
        Net net = getNet(netId);
        net.setStopTimeStamp(endTimeStamp);
        netRepository.save(net);
    }

    /**
     * Update a net
     *
     * @param id      the net id to update
     * @param updated the new net data to save
     * @return the saved net
     */
    @PreAuthorize("isAuthenticated()")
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
        Net saved = netRepository.save(existing);
        notificationService.sendNotification(
                "updated net \"" + saved.getName() + "\"",
                saved.getMembers(),
                RefetchEntityType.NET,
                saved.getId(),
                RefetchActionType.UPDATE
        );
        return saved;
    }

    /**
     * Add a member to a net
     *
     * @param netId  the net ID to add the member to. The net must exist.
     * @param userId the user ID to add as a member. The user must exist.
     * @return the saved net
     */
    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN')")
    @Transactional
    public Net addMemberToNet(Long netId, Long userId) {
        Net net = getNet(netId);
        Userx newMember = userxService.loadUser(userId)
                .orElseThrow(() -> new EntityNotFoundException("User with ID " + userId + " not found"));
        Set<Userx> members = net.getMembers();
        members.add(newMember);
        net.setMembers(members);
        Net saved = netRepository.save(net);

        notificationService.sendNotification(
                "added " + newMember.getUsername() + " to net \"" + saved.getName() + "\"",
                saved.getMembers(),
                RefetchEntityType.NET,
                saved.getId(),
                RefetchActionType.UPDATE
        );

        return saved;
    }

    /**
     * Remove a member from a net
     *
     * @param netId  the net ID to remove the member from. The net must exist.
     * @param userId the user ID to remove as a member. The user must exist.
     * @return the saved net
     */
    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN')")
    @Transactional
    public Net removeMemberFromNet(Long netId, Long userId) {
        Net net = getNet(netId);
        Userx memberToRemove = userxService.loadUser(userId)
                .orElseThrow(() -> new EntityNotFoundException("User with ID " + userId + " not found"));
        Set<Userx> members = net.getMembers();
        members.remove(memberToRemove);
        net.setMembers(members);
        Net saved = netRepository.save(net);

        notificationService.sendNotification(
                "removed " + memberToRemove.getUsername() + " from net \"" + saved.getName() + "\"",
                saved.getMembers(),
                RefetchEntityType.NET,
                saved.getId(),
                RefetchActionType.UPDATE
        );

        return saved;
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
