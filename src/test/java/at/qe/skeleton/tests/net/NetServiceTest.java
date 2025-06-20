package at.qe.skeleton.tests.net;

import at.qe.skeleton.exceptions.AccessDeniedException;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.UserxService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
public class NetServiceTest {

    @Autowired
    private NetService netService;
    @Autowired
    private NetRepository netRepository;
    @Autowired
    private UserxService userxService;
    @Autowired
    private PlaylistService playlistService;

    @PersistenceContext
    private EntityManager entityManager;

    private static final String NAME = "Test Net";
    private Net testNet;
    private Long testNetId;

    Playlist createPlaylist(String name, String description, State state) {
        Playlist playlist = new Playlist();
        playlist.setName(name);
        playlist.setDescription(description);
        playlist.setState(state);
        return playlistService.savePlaylist(playlist);
    }

    Net createNet(String name, ModeConfig modeConfig) {
        Userx user1 = userxService.getUserByUsername("user1"); // roles NET_ADMIN, NET_USER
        Userx user2 = userxService.getUserByUsername("user2"); // roles NET_USER
        Net net = new Net();
        net.setName(name);
        net.setModeConfig(modeConfig);
        net.setIsPlaying(true);
        net.setMembers(new HashSet<>(Set.of(user1, user2)));
        net.setDefaultPlaylist(createPlaylist("Default Playlist", "Default Playlist Description", State.PUBLIC));
        return netService.saveNet(net);
    }

    private void authenticateAs(String username, String... authorities) {
        List<org.springframework.security.core.GrantedAuthority> auths = Arrays.stream(authorities)
                .map(role -> (org.springframework.security.core.GrantedAuthority) () -> role)
                .toList();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, "password", auths));
    }

    @BeforeEach
    void setup() {
        clearTables();
        testNet = createNet("Test Net", new ModeConfig());
        this.testNetId = testNet.getId();
        Net otherNet = createNet("Other Net", new ModeConfig());
        otherNet.setMembers(new HashSet<>());
        netRepository.save(otherNet);
    }

    private void clearTables() {
        // Use native queries to delete data in the correct order
        entityManager.createNativeQuery("DELETE FROM sensor_station").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM raspberry").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM mode_config_assigned_timed_playbacks").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM timed_playback").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM cluster").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM net WHERE name = 'testNet'").executeUpdate();
        entityManager.createNativeQuery(
                "DELETE FROM playlist WHERE name = 'testPlaylist' OR name = 'secondPlaylist'")
                .executeUpdate();
        // Delete mode configs that aren't referenced anymore
        entityManager.createNativeQuery(
                "DELETE FROM mode_config WHERE id NOT IN (SELECT mode_config_id FROM cluster WHERE mode_config_id IS NOT NULL) AND id NOT IN (SELECT mode_config_id FROM net WHERE mode_config_id IS NOT NULL) AND id NOT IN (SELECT mode_config_id FROM room WHERE mode_config_id IS NOT NULL) AND id NOT IN (SELECT parent_id FROM mode_config WHERE parent_id IS NOT NULL)")
                .executeUpdate();
    }

    @Test
    @Transactional
    public void testSaveNet() {
        Net net = createNet(NAME, new ModeConfig());

        assertNotNull(net.getId());
        assertEquals(NAME, net.getName());

        Optional<Net> fromDb = netRepository.findById(net.getId());
        assertTrue(fromDb.isPresent(), "Net should exist in database");
    }

    @Test
    public void testSaveNetEmptyName() {
        assertThrows(InvalidEntityException.class, () -> createNet("", new ModeConfig()),
                "Expected exception for empty name");
    }

    @Test
    public void testSaveNetNoName() {
        assertThrows(InvalidEntityException.class, () -> createNet(null, new ModeConfig()),
                "Expected exception for null name");
    }

    @Test
    @Transactional
    public void testSaveNetNoModeConfig() {
        assertThrows(InvalidEntityException.class, () -> createNet(NAME, null),
                "Expected exception for null modeConfig");
    }

    @Test
    void testGetNetByIdAsSystemAdmin() {
        Net result = netService.getNet(testNetId);

        assertEquals(testNetId, result.getId());
        assertEquals(testNet.getName(), result.getName());

        assertThrows(EntityNotFoundException.class, () -> netService.getNet(9999L),
                "Expected exception for non-existent net");
    }

    @Test
    void testGetNetByIdAsMember() {
        authenticateAs("user1", "NET_ADMIN");
        Net result = netService.getNet(testNetId);
        assertEquals(testNetId, result.getId());
        assertEquals(testNet.getName(), result.getName());

        authenticateAs("user2", "NET_USER");
        Net result2 = netService.getNet(testNetId);
        assertEquals(testNetId, result2.getId());
        assertEquals(testNet.getName(), result2.getName());
    }

    @Test
    void testGetNetByIdNoMemberThrows() {
        authenticateAs("elvis", "NET_USER");
        assertThrows(AccessDeniedException.class, () -> netService.getNet(testNetId),
                "Expected exception for non-existent net");
    }

    @Test
    void testGetAllNetsAsSystemAdmin() {
        assertEquals(3, netService.getAllNets().size());
        assertEquals(testNet.getId(), netService.getAllNets().contains(testNet) ? testNetId : null);
        assertEquals(testNet.getName(), netService.getAllNets().contains(testNet) ? testNet.getName() : null);
    }

    @Test
    void testGetAllNetsAsMember() {
        authenticateAs("user1", "NET_ADMIN");
        assertEquals(2, netService.getAllNets().size());
        assertEquals(testNet.getId(), netService.getAllNets().contains(testNet) ? testNetId : null);
        assertEquals(testNet.getName(), netService.getAllNets().contains(testNet) ? testNet.getName() : null);
    }

    @Test
    void testGetAllNetsNoMember() {
        authenticateAs("elvis", "NET_USER");
        assertEquals(0, netService.getAllNets().size(), "Non-member should not have access to nets");
    }

    @Test
    @Transactional
    void testUpdateNetAsSystemAdmin() {
        final String NAME_NEW = "Updated Net Name";
        Net update = netService.getNet(testNetId);
        update.setName(NAME_NEW);
        Net updated = netService.updateNet(update.getId(), update);
        assertEquals(NAME_NEW, updated.getName());
    }

    @Test
    @Transactional
    void testUpdateNetAsMember() {
        final String NAME_NEW = "Updated Net Name";
        Net update = netService.getNet(testNetId);
        authenticateAs("user1", "NET_ADMIN");
        update.setName(NAME_NEW);
        Net updated = netService.updateNet(testNetId, update);
        assertEquals(NAME_NEW, updated.getName());
    }

    @Test
    void testUpdateNetNoMemberThrows() {
        final String NAME_NEW = "Updated Net Name";
        Net newNet = createNet(NAME_NEW, new ModeConfig());
        authenticateAs("elvis", "NET_USER");
        assertThrows(AccessDeniedException.class, () -> netService.updateNet(testNetId, newNet),
                "Expected exception for non-member update of net");
    }

    @Test
    void addMemberToNet() {
        Userx newUser = userxService.getUserByUsername("elvis");
        Net updated = netService.addMemberToNet(testNetId, newUser.getId());
        assertEquals(3, updated.getMembers().size());
        assertTrue(updated.getMembers().contains(newUser));
        assertThrows(EntityNotFoundException.class, () -> netService.addMemberToNet(9999L, newUser.getId()),
                "Expected exception for non-existent net");
        assertThrows(EntityNotFoundException.class, () -> netService.addMemberToNet(testNetId, 9999L),
                "Expected exception for non-existent user");
    }

    @Test
    void addMemberToNetNoSystemAdminThrows() {
        Userx newUser = userxService.getUserByUsername("elvis");
        authenticateAs("user1", "NET_USER");
        assertThrows(AuthorizationDeniedException.class, () -> netService.addMemberToNet(testNetId, newUser.getId()),
                "Expected exception for non-system admin trying to add member to net");
    }

    @Test
    @Transactional
    void removeMemberFromNet() {
        Userx existing = userxService.getUserByUsername("user1");
        assertTrue(netService.getNet(testNetId).getMembers().contains(existing));
        Net updated = netService.removeMemberFromNet(testNetId, existing.getId());
        assertEquals(1, updated.getMembers().size());
        assertFalse(updated.getMembers().contains(existing));
    }

    @Test
    @Transactional
    void removeMemberFromNetNoSystemAdminThrows() {
        Userx existing = userxService.getUserByUsername("user1");
        assertTrue(netService.getNet(testNetId).getMembers().contains(existing));
        authenticateAs("user2", "NET_USER");
        assertThrows(AuthorizationDeniedException.class,
                () -> netService.removeMemberFromNet(testNetId, existing.getId()),
                "Expected exception for non-system admin trying to remove member from net");
    }

    @Test
    public void testDeleteNet() {
        netService.deleteNet(testNetId);
        assertThrows(EntityNotFoundException.class, () -> netService.getNet(testNetId),
                "Expected exception for deleted net");
    }
}
