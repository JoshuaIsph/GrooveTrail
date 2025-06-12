package at.qe.skeleton.tests;

import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.*;
import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "user1", authorities = {"NET_ADMIN"})
public class RaspberryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClusterRepository clusterRepository;

    @Autowired
    private RaspberryRepository raspberryRepository;

    @Autowired
    private SongRepository songRepository;

    @Autowired
    private PlaylistRepository playlistRepository;

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String BASE_URL = "/api/raspberries";
    private static final String NAME_PL_DEFAULT = "Default Playlist";
    private static final String NAME_PL_CURRENT = "Current Playlist";
    private static final String DESC_PL_DEFAULT = "Default Playlist Description";
    private static final String DESC_PL_CURRENT = "Current Playlist Description";
    private static final State STATE = State.PRIVATE;
    private Long clusterId;
    private String clusterMode = null;
    private String timedPlayback = null;
    private Long defaultPlaylistId;
    private Long currentPlaylistId;
    private Long raspberryId;
    private static final String NAME_SONG = "Test Song";
    @Autowired
    private NetRepository netRepository;
    @Autowired
    private NetService netService;

    Playlist createPlaylist(String name, String description) {
        Playlist playlist = new Playlist();
        playlist.setName(name);
        playlist.setDescription(description);
        playlist.setState(STATE);
        return playlistService.savePlaylist(playlist);
    }

    @BeforeEach
    void setup() {
        Playlist defaultPlaylist = playlistService.getPlaylist(1L);
        Playlist currentPlaylist = playlistService.getPlaylist(1L);
        Net net = netService.getNet(1L);
        currentPlaylistId = 1L;

        Cluster cluster = new Cluster();
        cluster.setName("Test Cluster");
        cluster.setDefaultPlaylist(defaultPlaylist);
        cluster.setCurrentPlaylist(currentPlaylist);
        cluster.setNet(net);
        cluster = clusterRepository.save(cluster);
        clusterId = cluster.getId();

        Raspberry raspberry = new Raspberry();
        raspberry.setCluster(cluster);
        raspberry.setAddress("127.0.0.1");
        raspberry.setSensorStations(new ArrayList<>());
        raspberry = raspberryRepository.save(raspberry);
        raspberryId = raspberry.getId();
    }

    @Test
    void testGetRaspberrySettings() throws Exception {
        mockMvc.perform(get(BASE_URL + "/" + raspberryId + "/sync"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clusterId").value(clusterId))
                .andExpect(jsonPath("$.defaultPlaylist.id").value(1L))
                .andExpect(jsonPath("$.currentPlaylist.id").value(currentPlaylistId));
    }
}
