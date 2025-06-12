package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.RoomRepository;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RoomService {

    private final RoomRepository roomRepository;
    private final RaspberryService raspberryService;
    private final NotificationService notificationService;
    private final ModeConfigService modeConfigService;
    private final UserxService userxService;

    @Autowired
    public RoomService(RoomRepository roomRepository, RaspberryService raspberryService,
                       NotificationService notificationService, ModeConfigService modeConfigService, UserxService userxService) {
        this.roomRepository = roomRepository;
        this.raspberryService = raspberryService;
        this.notificationService = notificationService;
        this.modeConfigService = modeConfigService;
        this.userxService = userxService;
    }

    /**
     * Get a room by id
     *
     * @param id the ID of the room
     * @return the room if found
     */
    public Room getRoom(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id: " + id));
    }

    /**
     * get all rooms
     *
     * @return all existing rooms
     */
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    /**
     * get assigned SensorStation
     *
     * @param roomId the id of the room
     * @return the sensorstation of the room
     */
    public SensorStation getSensorStationOfRoom(Long roomId) {
        Room room = getRoom(roomId);
        if (room.getSensorStation() != null) {
            return room.getSensorStation();
        } else {
            throw new EntityNotFoundException("SensorStation not found for room with id: " + roomId);
        }
    }

    /**
     * Save a room
     *
     * @param room the room to save
     * @return the saved room
     */
    @PreAuthorize("hasAnyAuthority('NET_ADMIN', 'SYSTEM_ADMIN')")
    public Room saveRoom(Room room) {
        validateRoom(room);
        Room saved = roomRepository.save(room);
        if (room.getId() == null) {
            notificationService.sendNotifications(
                    "created room \"" + saved.getName() + "\" in building \"" + saved.getBuilding().getName() + "\"",
                    saved.getBuilding().getNet().getMembers(),
                    RefetchEntityType.ROOM,
                    saved.getId(),
                    RefetchActionType.CREATE
            );
        }
        return saved;
    }

    /**
     * Update a room
     *
     * @param id      the id of the room to update
     * @param updated the data to update the room to
     * @return the updated room
     */
    @PreAuthorize("hasAuthority('NET_ADMIN')")
    public Room updateRoom(Long id, Room updated) {
        validateRoom(updated);
        Room existing = getRoom(id);
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setSensorStation(updated.getSensorStation());
        if (!existing.getModeConfig().equals(updated.getModeConfig())) {
            ModeConfig updatedConfig = modeConfigService.updateModeConfig(existing.getModeConfig(),
                    updated.getModeConfig());
            existing.setModeConfig(updatedConfig);
            if (existing.getSensorStation() != null) {
                notificationService.notifyCluster(List.of(existing.getSensorStation().getRaspberry().getCluster()));
            }
        }


        Room saved = saveRoom(existing);
        notificationService.sendNotifications(
                "updated room \"" + saved.getName() + "\" in building \"" + saved.getBuilding().getName() + "\"",
                saved.getBuilding().getNet().getMembers(),
                RefetchEntityType.ROOM,
                saved.getId(),
                RefetchActionType.UPDATE
        );
        return saved;
    }

    /**
     * toggle nightmode
     *
     * @param id the room id to toggle the nightmode of
     * @return the updated room
     */
    @PreAuthorize("hasAuthority('NET_ADMIN')")
    public Room toggleNightmode(Long id) {
        Room room = getRoom(id);
        ModeConfig modeConfig = room.getModeConfig();
        ModeConfig updated = modeConfigService.toggleNightMode(modeConfig);
        room.setModeConfig(updated);
        saveRoom(room);
        notificationService.sendNotifications(
                "updated room \"" + room.getName() + "\" in building \"" + room.getBuilding().getName() + "\"",
                room.getBuilding().getNet().getMembers(),
                RefetchEntityType.ROOM,
                room.getId(),
                RefetchActionType.UPDATE
        );
        return room;
    }

    /**
     * delete a room
     *
     * @param id the room id to delete
     */
    @PreAuthorize("hasAuthority('NET_ADMIN')")
    public void deleteRoom(Long id) {
        Room room = getRoom(id);
        if (room.getSensorStation() != null) {
            notificationService.notifyCluster(List.of(room.getSensorStation().getRaspberry().getCluster()));
        }
        notificationService.sendNotifications(
                "deleted room \"" + room.getName() + "\" in building \"" + room.getBuilding().getName() + "\"",
                room.getBuilding().getNet().getMembers(),
                RefetchEntityType.ROOM,
                room.getId(),
                RefetchActionType.DELETE
        );
        roomRepository.delete(room);
    }

    /**
     * Validate a room
     *
     * @param room the room to validate
     */
    private void validateRoom(Room room) {
        validateCondition(room != null, "Room must not be null");
        validateCondition(room.getName() != null, "Name must not be null");
        validateCondition(!room.getName().isEmpty(), "Name must not be empty");
        validateCondition(room.getBuilding() != null, "Room must be assigned to a building");
        validateCondition(room.getModeConfig() != null, "ModeConfig must not be null");
    }

    /**
     * Get all rooms without sensor stations
     *
     * @return a list of all rooms that don't have a sensor station assigned
     */
    public List<Room> getRoomsWithoutSensorStation() {
        List<Room> allRooms = roomRepository.findAll();
        return allRooms.stream()
                .filter(room -> room.getSensorStation() == null)
                .collect(Collectors.toList());
    }

    /**
     * Get all rooms without sensor stations for a specific net
     *
     * @param netId the ID of the net to filter by
     * @return a list of all rooms in the specified net that don't have a sensor
     *         station assigned
     */
    public List<Room> getRoomsWithoutSensorStationByNet(Long netId) {
        List<Room> allRooms = roomRepository.findAll();

        return allRooms.stream()
                .filter(room -> room.getSensorStation() == null)
                .filter(room -> room.getBuilding() != null &&
                        room.getBuilding().getNet() != null &&
                        room.getBuilding().getNet().getId().equals(netId)) // for now ugly workaround
                .collect(Collectors.toList());
    }

    // TODO INCLUDE IN TESTS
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