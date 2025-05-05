package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.model.Room;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ScheduledFuture;

@Service

public class PlaybackService {
    private final PlaylistService playlistService;
    private final RaspberryService raspberryService;
    private final RoomService roomService;
    private final TaskScheduler taskScheduler;
    private final RestTemplate restTemplate;

    private final Map<Long, ScheduledFuture<?>> activeTimeouts = new HashMap<>();
    private Duration timeoutDuration = Duration.ofSeconds(120); // Default timeout duration

    @Autowired
    public PlaybackService(PlaylistService playlistService, RaspberryService raspberryService, TaskScheduler taskScheduler, RoomService roomService, RestTemplate restTemplate) {
        this.playlistService = playlistService;
        this.raspberryService = raspberryService;
        this.roomService = roomService;
        this.restTemplate = restTemplate;

        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(5);
        scheduler.initialize();
        this.taskScheduler = scheduler;
    }

    public void stopPlayback(Long roomId) {
        // Cancel any existing timeout for this Raspberry Pi
        cancelTimeout(roomId);
        Room room = roomService.loadRoom(roomId)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id: " + roomId));

        Raspberry raspberry = room.getRaspberry();
        String ipAddress = raspberry.getIpAddress();
        String url = "http://" + ipAddress + ":8000/stop/" + roomId;
        try {
            restTemplate.put(url, null);
        } catch (RestClientException e) {
            // Handle exception appropriately
            System.err.println("Error stopping playback: " + e.getMessage());
        }
    }

    public void startPlaybackWithTimeout(Long roomId, Long playlistId) {
        // Get the room that initiated the playback
        Room initiatingRoom = roomService.loadRoom(roomId)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id: " + roomId));

        // Get the raspberry and cluster
        Raspberry raspberry = initiatingRoom.getRaspberry();
        Cluster cluster = raspberry.getCluster();

        // Get all raspberries in the cluster
        List<Raspberry> clusterRaspberries = raspberryService.getRaspberriesByCluster(cluster);

        // Get the playlist
        Playlist playlist = playlistService.getPlaylist(playlistId)
                .orElseThrow(() -> new EntityNotFoundException("Playlist not found with id: " + playlistId));

        // For each raspberry in the cluster
        for (Raspberry clusterRaspberry : clusterRaspberries) {
            // Get all rooms for this raspberry
            List<Room> raspberryRooms = roomService.getRoomsByRaspberry(clusterRaspberry);

            // For each room, start playback and set timeout
            for (Room room : raspberryRooms) {
                Long currentRoomId = room.getId();

                // Cancel any existing timeout first
                cancelTimeout(currentRoomId);

                // Start playback for this room
                String ipAddress = clusterRaspberry.getIpAddress();
                String url = "http://" + ipAddress + ":8000/play/" + currentRoomId + "/" + playlistId;

                try {
                    // Make the request to start playback
                    restTemplate.put(url, null);

                    // Schedule a new timeout
                    ScheduledFuture<?> future = taskScheduler.schedule(
                            () -> stopPlayback(currentRoomId),
                            Instant.now().plus(timeoutDuration)
                    );

                    // Store the timeout
                    activeTimeouts.put(currentRoomId, future);

                } catch (RestClientException e) {
                    // Handle exception appropriately
                    System.err.println("Error starting playback for room " + currentRoomId + ": " + e.getMessage());
                }
            }
        }
    }

    public void handleMotionDetection(Long roomId) {
        // Reset the timeout by canceling existing one
        cancelTimeout(roomId);

        // Create a new timeout
        ScheduledFuture<?> future = taskScheduler.schedule(
                () -> stopPlayback(roomId),
                Instant.now().plus(timeoutDuration)
        );

        // Store the new timeout
        activeTimeouts.put(roomId, future);
    }

    public void cancelTimeout(Long roomId) {
        ScheduledFuture<?> future = activeTimeouts.get(roomId);
        if (future != null) {
            future.cancel(false);
            activeTimeouts.remove(roomId);
        }
    }

    public void setTimeoutDuration(Duration duration) {
        this.timeoutDuration = duration;
    }

    public Duration getTimeoutDuration() {
        return timeoutDuration;
    }


}
