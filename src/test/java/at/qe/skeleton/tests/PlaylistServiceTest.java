package at.qe.skeleton.tests;

import at.qe.skeleton.exceptions.AccessDeniedException;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.SongRepository;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.RaspberryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@WithMockUser(username = "user1", authorities = {"NET_USER"})
public class PlaylistServiceTest {

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private PlaylistRepository playlistRepository;

    @MockBean
    private RaspberryService raspberryService;

    @Autowired
    private SongRepository songRepository;

    private static final String NAME_PUBLIC = "Test Public Playlist Name";
    private static final String DESCRIPTION_PUBLIC = "Test Public Playlist Description";
    private static final State STATE_PUBLIC = State.PUBLIC;

    Playlist playlistPublic;
    Song song;

    Playlist createPlaylist(String name, String description, State state) {
        Playlist playlist = new Playlist();
        playlist.setName(name);
        playlist.setDescription(description);
        playlist.setState(state);
        return playlistService.savePlaylist(playlist);
    }

    Song createSong(String name, String artist, String path, int duration) {
        Song song = new Song();
        song.setName(name);
        song.setArtist(artist);
        song.setPath(path);
        song.setDuration(duration);
        return songRepository.save(song);
    }


    private void authenticateAs(String username, String... authorities) {
        List<org.springframework.security.core.GrantedAuthority> auths =
                Arrays.stream(authorities)
                        .map(role -> (org.springframework.security.core.GrantedAuthority) () -> role)
                        .toList();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, "password", auths)
        );
    }

    @BeforeEach
    void setup() {
        playlistRepository.findAll().forEach(playlist -> playlistRepository.delete(playlist));
        songRepository.findAll().forEach(song -> songRepository.delete(song));

        playlistPublic = createPlaylist(NAME_PUBLIC, DESCRIPTION_PUBLIC, STATE_PUBLIC);
        song = createSong("Test song", "Test song artist", "/test/path", 100);
    }

    @Test
    public void testSavePlaylist() {
        Playlist playlist = createPlaylist(NAME_PUBLIC, DESCRIPTION_PUBLIC, STATE_PUBLIC);
        Playlist saved = playlistService.savePlaylist(playlist);

        assertNotNull(saved.getId());
        assertEquals(NAME_PUBLIC, saved.getName());

        Optional<Playlist> fromDb = playlistRepository.findById(saved.getId());
        assertTrue(fromDb.isPresent(), "Playlist should exist in database");
    }

    @Test
    public void testSavePlaylistEmptyName() {
        Playlist playlist = new Playlist();
        playlist.setName("");
        playlist.setDescription("desc");
        playlist.setState(State.PUBLIC);

        assertThrows(InvalidEntityException.class, () -> playlistService.savePlaylist(playlist),
                "Expected exception for empty name");
    }

    @Test
    public void testSavePlaylistNoName() {
        Playlist playlist = new Playlist();
        playlist.setName(null);
        playlist.setDescription("desc");
        playlist.setState(State.PUBLIC);

        assertThrows(InvalidEntityException.class, () -> playlistService.savePlaylist(playlist),
                "Expected exception for null name");
    }

    @Test
    public void testSavePlaylistNoState() {
        Playlist playlist = new Playlist();
        playlist.setName("Unnamed but valid");
        playlist.setDescription("desc");

        Playlist saved = playlistService.savePlaylist(playlist);

        assertEquals(State.DRAFT, saved.getState(), "State should default to DRAFT if not set");
    }

    @Test
    public void testSavePlaylistNoOwner() {
        Playlist playlist = new Playlist();
        playlist.setName("Missing Owner");
        playlist.setDescription("desc");
        playlist.setState(State.PUBLIC);
        playlist.setId(42L);

        assertThrows(InvalidEntityException.class, () -> playlistService.savePlaylist(playlist),
                "Expected exception for missing owner on non-new playlist");
    }

    @Test
    void testGetPlaylistById() {
        Optional<Playlist> result = playlistService.getPlaylist(playlistPublic.getId());

        assertTrue(result.isPresent());
        assertEquals(playlistPublic.getId(), result.get().getId());
        assertEquals(playlistPublic.getName(), result.get().getName());
        assertEquals(playlistPublic.getDescription(), result.get().getDescription());
        assertEquals(playlistPublic.getState(), result.get().getState());

        Optional<Playlist> notFound = playlistService.getPlaylist(9999L);
        assertFalse(notFound.isPresent(), "Non-existent playlist should not be found");

        Playlist privatePlaylist = createPlaylist("Private Playlist", "Private Playlist Description", State.PRIVATE);
        Playlist draftPlaylist = createPlaylist("Draft Playlist", "Draft Playlist Description", State.DRAFT);

        authenticateAs("user2", "NET_USER");

        assertThrows(AccessDeniedException.class, () -> {
            playlistService.getPlaylist(privatePlaylist.getId());
        }, "Should throw AccessDeniedException for not owned playlist");
        assertThrows(AccessDeniedException.class, () -> {
            playlistService.getPlaylist(draftPlaylist.getId());
        }, "Should throw AccessDeniedException for not owned playlist");
    }

    @Test
    void testGetAllPlaylists() {
        Playlist privatePlaylistUser1 = createPlaylist("Private Playlist", "Private Playlist Description", State.PRIVATE);
        Playlist draftPlaylistUser1 = createPlaylist("Draft Playlist", "Draft Playlist Description", State.DRAFT);
        authenticateAs("user2", "NET_USER");
        Playlist privatePlaylistUser2 = createPlaylist("User2 Playlist", "User2 Playlist Description", State.PRIVATE);
        List<Playlist> playlists = playlistService.getAllPlaylists();
        assertEquals(2, playlists.size());
        assertTrue(playlists.contains(playlistPublic));
        assertTrue(playlists.contains(privatePlaylistUser2));
        assertFalse(playlists.contains(privatePlaylistUser1));
        assertFalse(playlists.contains(draftPlaylistUser1));
    }

    @Test
    void testUpdatePlaylist() {
        final String NAME_NEW = "Updated Playlist Name";
        Playlist existing = playlistService.getPlaylist(playlistPublic.getId())
                .orElseThrow();
        Playlist newPlaylist = createPlaylist(NAME_NEW, DESCRIPTION_PUBLIC, STATE_PUBLIC);
        Playlist updated = playlistService.updatePlaylist(existing.getId(), newPlaylist);

        assertEquals(NAME_NEW, updated.getName());
        assertThrows(EntityNotFoundException.class, () -> {
            playlistService.updatePlaylist(9999L, new Playlist());
        }, "Should throw EntityNotFoundException for non-existent playlist");
        authenticateAs("user2", "NET_USER");

        Playlist updatedUser2 = createPlaylist("Updated Playlist Name", DESCRIPTION_PUBLIC, STATE_PUBLIC);

        assertThrows(AccessDeniedException.class, () -> {
            playlistService.updatePlaylist(playlistPublic.getId(), updatedUser2);
        }, "Should throw AccessDeniedException for not owned playlist");
    }

    @Test
    @Transactional
    void testAddSongToPlaylist() {
        Playlist updatedPlaylist = playlistService.addSongToPlaylist(playlistPublic.getId(), song.getId());

        assertNotNull(updatedPlaylist.getSongs());
        assertEquals(1, updatedPlaylist.getSongs().size());
        assertTrue(updatedPlaylist.getSongs().contains(song));

        authenticateAs("user2", "NET_USER");

        assertThrows(AccessDeniedException.class, () -> {
            playlistService.addSongToPlaylist(playlistPublic.getId(), song.getId());
        }, "Should throw AccessDeniedException for not owned playlist");
    }

    @Test
    @Transactional
    void testRemoveSongFromPlaylist() {
        playlistService.addSongToPlaylist(playlistPublic.getId(), song.getId());
        Playlist playlistWithSong = playlistService.getPlaylist(playlistPublic.getId()).orElseThrow();

        assertEquals(1, playlistWithSong.getSongs().size());

        playlistService.removeSongFromPlaylist(playlistPublic.getId(), song.getId());
        Playlist updated = playlistService.getPlaylist(playlistPublic.getId()).orElseThrow();

        assertFalse(updated.getSongs().contains(song));

        authenticateAs("user2", "NET_USER");

        assertThrows(AccessDeniedException.class, () -> {
            playlistService.removeSongFromPlaylist(playlistPublic.getId(), song.getId());
        }, "Should throw AccessDeniedException for not owned playlist");
    }

    @Test
    public void testDeletePlaylist() {
        Long id = playlistPublic.getId();
        playlistService.deletePlaylist(id);

        Optional<Playlist> loaded = playlistService.getPlaylist(id);
        assertTrue(loaded.isEmpty());

        Playlist newPlaylist = createPlaylist("Owned by user1", "desc", State.PUBLIC);
        authenticateAs("user2", "NET_USER");

        assertThrows(AccessDeniedException.class, () -> {
            playlistService.deletePlaylist(newPlaylist.getId());
        }, "Should throw AccessDeniedException for not owned playlist");
    }
}
