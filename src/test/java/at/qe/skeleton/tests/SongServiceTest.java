package at.qe.skeleton.tests;

import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import at.qe.skeleton.services.SongService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.Resource;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link SongService}.
 */
@SpringBootTest
@Transactional
@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
public class SongServiceTest {

    @Autowired
    private SongService songService;

    @Autowired
    private SongRepository songRepository;

    private Song testSong;

    @BeforeEach
    public void setupData() {
        songRepository.findAll().forEach(song -> songRepository.delete(song));

        testSong = new Song();
        testSong.setName("Erik Satie - Gymnopedie No. 1");
        testSong.setArtist("Kevin MacLeod");
        testSong.setDuration(187);
        testSong.setPath("audio/kevin-macleod-erik-satie-gymnopedie-no1.mp3");
        songRepository.save(testSong);
    }

    @Test
    public void testGetCluster() {
        Optional<Resource> found = songService.getSongFile(testSong.getId());
        assertTrue(found.isPresent(), "Song should be found");

        Optional<Resource> notFound = songService.getSongFile(9999L);
        assertFalse(notFound.isPresent(), "Non-existent song file should not be found");
    }
}