package at.qe.skeleton.tests;

import at.qe.skeleton.dtos.PlaylistCreateDTO;
import at.qe.skeleton.mappers.PlaylistCreateMapper;
import at.qe.skeleton.mappers.PlaylistUpdateMapper;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.SongRepository;
import at.qe.skeleton.services.PlaylistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class PlaylistServiceTest {

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private PlaylistCreateMapper playlistCreateMapper;

    @Autowired
    private PlaylistUpdateMapper playlistUpdateMapper;

    @Autowired
    private PlaylistRepository playlistRepository;

    @Autowired
    private SongRepository songRepository;

    private static final String NAME_PUBLIC = "Test Public Playlist Name";
    private static final String DESCRIPTION_PUBLIC = "Test Public Playlist Description";
    private static final State STATE_PUBLIC = State.PUBLIC;

    Playlist playlistPublic;
    Song song;

    @BeforeEach
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void setup() {
        playlistRepository.findAll().forEach(playlist -> playlistRepository.delete(playlist));
        songRepository.findAll().forEach(song -> songRepository.delete(song));

        playlistPublic = new Playlist();
        playlistPublic.setName(NAME_PUBLIC);
        playlistPublic.setDescription(DESCRIPTION_PUBLIC);
        playlistPublic.setState(STATE_PUBLIC);
        playlistService.savePlaylist(playlistPublic);

        song = new Song();
        song.setName("Test song");
        song.setArtist("Test song artist");
        song.setPath("/test/path");
        song.setDuration(100);
        songRepository.save(song);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testCreatePlaylist() {
        PlaylistCreateDTO dto = new PlaylistCreateDTO(NAME_PUBLIC,DESCRIPTION_PUBLIC,STATE_PUBLIC);
        Playlist playlist = playlistCreateMapper.mapFrom(dto);
        Playlist saved = playlistService.savePlaylist(playlist);

        assertNotNull(saved.getId());
        assertEquals(NAME_PUBLIC, saved.getName());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetPlaylistById() {
        Optional<Playlist> result = playlistService.getPlaylist(playlistPublic.getId());

        assertTrue(result.isPresent());
        assertEquals(NAME_PUBLIC, result.get().getName());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetNetByIdNotFound() {
        Optional<Playlist> result = playlistService.getPlaylist(99999L);

        assertTrue(result.isEmpty());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testGetAllNets() {
        List<Playlist> playlists = playlistService.getAllPlaylists();

        assertEquals(1, playlists.size());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testUpdatePlaylist() {
        final String NAME_NEW = "Updated Playlist Name";
        PlaylistCreateDTO dto = new PlaylistCreateDTO(NAME_NEW, DESCRIPTION_PUBLIC, STATE_PUBLIC);
        Playlist existing = playlistService.getPlaylist(playlistPublic.getId())
                .orElseThrow();
        Playlist updated = playlistService.savePlaylist(playlistUpdateMapper.update(existing, dto));

        assertEquals(NAME_NEW, updated.getName());
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    void testAddSongToPlaylist() {
        Playlist updatedPlaylist = playlistService.addSongToPlaylist(playlistPublic.getId(), song.getId());

        assertNotNull(updatedPlaylist.getSongs());
        assertEquals(1, updatedPlaylist.getSongs().size());
        assertTrue(updatedPlaylist.getSongs().contains(song));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    @Transactional
    void testRemoveSongFromPlaylist() {
        playlistService.addSongToPlaylist(playlistPublic.getId(), song.getId());
        Playlist playlistWithSong = playlistService.getPlaylist(playlistPublic.getId()).orElseThrow();

        assertEquals(1, playlistWithSong.getSongs().size());

        playlistService.removeSongFromPlaylist(playlistPublic.getId(), song.getId());
        Playlist updated = playlistService.getPlaylist(playlistPublic.getId()).orElseThrow();

        assertFalse(updated.getSongs().contains(song));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testDeleteNet() {
        Playlist playlistDelete = playlistService.savePlaylist(playlistCreateMapper.mapFrom(new PlaylistCreateDTO(NAME_PUBLIC, DESCRIPTION_PUBLIC, STATE_PUBLIC)));
        Long id = playlistDelete.getId();

        playlistService.deletePlaylist(id);

        Optional<Playlist> loaded = playlistService.getPlaylist(id);
        assertTrue(loaded.isEmpty());
    }
}
