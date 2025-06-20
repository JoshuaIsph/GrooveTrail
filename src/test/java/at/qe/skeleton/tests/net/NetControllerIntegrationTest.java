package at.qe.skeleton.tests.net;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.ArrayList;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "admin", authorities = { "SYSTEM_ADMIN" })
public class NetControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Constants for test data IDs - from test-data.sql
    private static final Long NET_ID = 1L; // Home Net
    private static final Long PLAYLIST_ID = 1L; // Piano Pieces
    private static final Long USER_ID_USER1 = 2000L; // user1 (NET_ADMIN, NET_USER)
    private static final Long USER_ID_USER2 = 3000L; // user2 (NET_USER)
    private static final Long TIMED_PLAYBACK_ID = 10L; // Business Hours

    @BeforeEach
    public void setUp() {
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    void testGetAllNets() throws Exception {
        mockMvc.perform(get("/api/nets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + NET_ID + ")].name").value("Home Net"))
                .andExpect(jsonPath("$[?(@.id == " + NET_ID + ")].defaultPlaylist.id").value(1));
    }

    @Test
    void testGetNetById() throws Exception {
        mockMvc.perform(get("/api/nets/{id}", NET_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(NET_ID))
                .andExpect(jsonPath("$.name").value("Home Net"))
                .andExpect(jsonPath("$.defaultPlaylist.id").value(PLAYLIST_ID));
    }

    @Test
    void testGetNetByIdNotFound() throws Exception {
        Long nonExistentNetId = 9999L;
        mockMvc.perform(get("/api/nets/{id}", nonExistentNetId))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetMembersOfNetById() throws Exception {
        mockMvc.perform(get("/api/nets/{id}/members", NET_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(NET_ID))
                .andExpect(jsonPath("$.name").value("Home Net"))
                .andExpect(jsonPath("$.members").isArray())
                .andExpect(jsonPath("$.members.length()").value(2)); // admin and user1 are members
    }

    @Test
    void testCreateNet() throws Exception {
        NetCreateDTO dto = new NetCreateDTO("New Test Net", PLAYLIST_ID);

        mockMvc.perform(post("/api/nets")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New Test Net"))
                .andExpect(jsonPath("$.defaultPlaylist.id").value(PLAYLIST_ID));
    }

    @Test
    void testUpdateNet() throws Exception {
        ModeConfigDTO configDto = new ModeConfigDTO(
                30, // timeout
                true, // eco
                true, // night mode
                LocalTime.of(22, 0), // night start
                LocalTime.of(6, 0), // night end
                new ArrayList<>() // timed playbacks
        );

        PlaylistDTO playlistDTO = new PlaylistDTO(
                PLAYLIST_ID,
                "Piano Pieces",
                null,
                true,
                State.PUBLIC,
                null);

        NetDTO updateDto = new NetDTO(
                NET_ID,
                "Updated Home Net",
                configDto,
                playlistDTO,
                playlistDTO,
                false, null, null, null);

        mockMvc.perform(put("/api/nets/{id}", NET_ID)
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(NET_ID))
                .andExpect(jsonPath("$.name").value("Updated Home Net"))
                .andExpect(jsonPath("$.modeConfig.eco").value(true))
                .andExpect(jsonPath("$.modeConfig.timeout").value(30))
                .andExpect(jsonPath("$.modeConfig.nightMode").value(true));
    }

    @Test
    @WithMockUser(username = "user1", authorities = { "NET_ADMIN" })
    void testAssignTimedPlayback() throws Exception {
        mockMvc.perform(post("/api/nets/{netId}/timedPlaybacks/{timedPlaybackId}", NET_ID, TIMED_PLAYBACK_ID)
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modeConfig.assignedTimedPlaybacks[0].id").value(TIMED_PLAYBACK_ID))
                .andExpect(jsonPath("$.modeConfig.assignedTimedPlaybacks[0].name").value("Business Hours"));
    }

    @Test
    @WithMockUser(username = "user1", authorities = { "NET_ADMIN" })
    void testRemoveTimedPlayback() throws Exception {
        // First assign the timed playback
        mockMvc.perform(post("/api/nets/{netId}/timedPlaybacks/{timedPlaybackId}", NET_ID, TIMED_PLAYBACK_ID)
                .with(SecurityMockMvcRequestPostProcessors.csrf()));

        // Then remove it
        mockMvc.perform(delete("/api/nets/{netId}/timedPlaybacks/{timedPlaybackId}", NET_ID, TIMED_PLAYBACK_ID)
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modeConfig.assignedTimedPlaybacks").isEmpty());
    }

    @Test
    @WithMockUser(username = "user1", authorities = { "NET_ADMIN" })
    void testAddMemberToNet() throws Exception {
        // Use user2 (id 3000) as the user to add
        mockMvc.perform(post("/api/nets/{netId}/members/{userId}", NET_ID, USER_ID_USER2)
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members[?(@.id == " + USER_ID_USER2 + ")].username").value("user2"));
    }

    @Test
    @WithMockUser(username = "user1", authorities = { "NET_ADMIN" })
    void testRemoveMemberFromNet() throws Exception {
        // Use user1 (id 2000) who is already a member of the network
        mockMvc.perform(delete("/api/nets/{netId}/members/{userId}", NET_ID, USER_ID_USER1)
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members[?(@.id == " + USER_ID_USER1 + ")]").doesNotExist());
    }

    @Test
    void testDeleteNet() throws Exception {
        // Create a new net to delete since we don't want to delete the main test net
        NetCreateDTO dto = new NetCreateDTO("Net To Delete", PLAYLIST_ID);

        String responseContent = mockMvc.perform(post("/api/nets")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Extract the ID of the newly created net from the response
        Long newNetId = objectMapper.readTree(responseContent).get("id").asLong();

        // Delete the net
        mockMvc.perform(delete("/api/nets/{id}", newNetId)
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isNoContent());

        // Verify the net was deleted
        mockMvc.perform(get("/api/nets/{id}", newNetId))
                .andExpect(status().isNotFound());
    }

    @Test
    void testInvalidNetUpdate() throws Exception {
        // Create an invalid update DTO with null name
        NetDTO updateDto = new NetDTO(
                NET_ID,
                null, // invalid: null name
                new ModeConfigDTO(30, false, false, null, null, new ArrayList<>()),
                new PlaylistDTO(PLAYLIST_ID, "Piano Pieces", null, true, State.PUBLIC, null),
                new PlaylistDTO(PLAYLIST_ID, "Piano Pieces", null, true, State.PUBLIC, null),
                false,
                null,
                null, null);

        mockMvc.perform(put("/api/nets/{id}", NET_ID)
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isBadRequest());
    }
}