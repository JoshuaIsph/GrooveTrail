package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.model.*;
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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;


//todo: are timeouts cancelled for single rooms when playback starts?
//todo: how is the playback handled when room timer is down and a motion is detected?
//todo: should raspberryservice function be used for post request?
@Service

public class PlaybackService {
    private final RaspberryService raspberryService;
    private final RoomService roomService;
    private final TaskScheduler taskScheduler;
    private final RestTemplate restTemplate;

    private final Map<Long, ScheduledFuture<?>> activeTimeouts = new ConcurrentHashMap<>();
    private Duration timeoutDuration = Duration.ofSeconds(120); // Default timeout duration

    @Autowired
    public PlaybackService(RaspberryService raspberryService, TaskScheduler taskScheduler, RoomService roomService, RestTemplate restTemplate) {
        this.raspberryService = raspberryService;
        this.roomService = roomService;
        this.restTemplate = restTemplate;
        this.taskScheduler = taskScheduler;
    }

    public void stopPlayback(Long roomId) {
        // Cancel any existing timeout for this Raspberry Pi
        cancelTimeout(roomId);

        Room room = roomService.loadRoom(roomId)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id: " + roomId));

        SensorStation sensorStation = room.getSensorStations().stream().findFirst()
                .orElseThrow(() -> new EntityNotFoundException("No sensor station found for room with id: " + roomId));

        Raspberry raspberry = sensorStation.getRaspberry();

        String address = raspberry.getAddress();
        String url = "http://" + address + ":8000/stop";

        // send a request to stop playback
        raspberryService.postToRaspberry(url, null);
        //todo: Alternatively, you can use restTemplate to send a PUT request
        /*try {
            restTemplate.put(url, null);
        } catch (RestClientException e) {
            // Handle exception appropriately
            System.err.println("Error stopping playback: " + e.getMessage());
        }*/
    }

    public void startPlaybackWithTimeout(Long roomId, boolean firstStart) {
        // Get the room that initiated the playback
        Room initiatingRoom = roomService.loadRoom(roomId)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id: " + roomId));

        // Get the raspberry and cluster
        Raspberry raspberry = initiatingRoom.getSensorStations().getFirst().getRaspberry();

        Cluster cluster = raspberry.getCluster();

        // Get all raspberries in the cluster
        List<Raspberry> clusterRaspberries = raspberryService.getRaspberriesByCluster(cluster);

        // Get all rooms in the cluster
        List<Room> clusterRooms = clusterRaspberries.stream()
                .flatMap(x -> x.getSensorStations().stream())
                .map(SensorStation::getRoom).toList();

        // Cancel existing timeouts for all rooms in the cluster
        if (firstStart) {
            for (Room clusterRoom : clusterRooms) {
                Long currentRoomId = clusterRoom.getId();
                // Cancel existing timeout for the current room
                cancelTimeout(currentRoomId);

                // Schedule a new timeout
                ScheduledFuture<?> future = taskScheduler.schedule(
                        () -> stopPlayback(currentRoomId),
                        Instant.now().plus(timeoutDuration)
                );

                // Store the timeout
                activeTimeouts.put(currentRoomId, future);
            }
        } else {
            // Cancel existing timeout for the current room
            cancelTimeout(roomId);

            // Schedule a new timeout
            ScheduledFuture<?> future = taskScheduler.schedule(
                    () -> stopPlayback(roomId),
                    Instant.now().plus(timeoutDuration)
            );

            // Store the timeout
            activeTimeouts.put(roomId, future);
        }

        for (Raspberry clusterRaspberry : clusterRaspberries) {
            String address = clusterRaspberry.getAddress();
            String url = "http://" + address + ":8000/play/" + roomId;
            // send a request to start playback
            raspberryService.postToRaspberry(url, null);
        }

                /*try {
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
                }*/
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

        // send a playback request to the raspberry
        startPlaybackWithTimeout(roomId, false);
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
