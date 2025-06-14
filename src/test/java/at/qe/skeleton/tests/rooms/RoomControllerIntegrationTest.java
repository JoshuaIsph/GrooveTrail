package at.qe.skeleton.tests.rooms;

import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.mappers.RoomMapper;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.RoomService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "admin", authorities = {"NET_ADMIN"})
class RoomControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RoomService roomService;

    @Autowired
    private RoomMapper roomMapper;

    private final Long ROOM_ID = 1L;

    @Test
    void testGetRoom() throws Exception {
        mockMvc.perform(get("/api/rooms/" + ROOM_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ROOM_ID));
    }

    @Test
    void testGetSensorStationOfRoom() throws Exception {
        mockMvc.perform(get("/api/rooms/" + ROOM_ID + "/sensorStation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    @Transactional
    void testUpdateRoom() throws Exception {
        Room room = roomService.getRoom(ROOM_ID);
        room.setName("Updated Room");
        RoomDTO updatedDto = roomMapper.mapTo(room);
        mockMvc.perform(put("/api/rooms/" + ROOM_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Room"));
    }

    @Test
    void testToggleNightmode() throws Exception {
        mockMvc.perform(patch("/api/rooms/" + ROOM_ID + "/toggle-nightmode"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ROOM_ID));
    }

    @Test
    void testDeleteRoom() throws Exception {
        mockMvc.perform(delete("/api/rooms/" + ROOM_ID))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/rooms/" + ROOM_ID))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetRoomsWithoutSensorStationByNet() throws Exception {
        mockMvc.perform(get("/api/rooms/without-sensor-station/by-net/1"))
                .andExpect(status().isOk());
    }
}
