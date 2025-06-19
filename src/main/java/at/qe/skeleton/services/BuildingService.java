package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.BuildingRepository;
import at.qe.skeleton.repositories.RoomRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.*;

@PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN', 'NET_USER')")
@Service
public class BuildingService {
    private final BuildingRepository buildingRepository;
    private final RoomRepository roomRepository;
    private final RoomService roomService;
    private final NotificationService notificationService;

    public BuildingService(BuildingRepository buildingRepository, RoomRepository roomRepository, RoomService roomService, NotificationService notificationService) {
        this.buildingRepository = buildingRepository;
        this.roomRepository = roomRepository;
        this.roomService = roomService;
        this.notificationService = notificationService;
    }

    /**
     * Get a specific building by its ID
     *
     * @param id the building ID
     * @return the building if found
     */
    public Building getBuilding(long id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Building not found with id: " + id));
    }

    /**
     * Get all buildings
     *
     * @return list of all buildings
     */
    public List<Building> getAllBuildings() {
        return buildingRepository.findAll();
    }

    /**
     * Get all buildings for a specific net
     *
     * @param netId the id of the net
     * @return the buildings inside the net
     */
    public List<Building> getBuildingsByNet(Long netId) {
        return buildingRepository.findByNet_Id(netId);
    }


    /**
     * Get all rooms in a building
     *
     * @param id the id of the building
     * @return the rooms inside the building
     */
    public List<Room> getRoomsByBuilding(long id) {
        Building building = getBuilding(id);
       return new ArrayList<>(building.getRooms());
    }

    /**
     * save a new building
     *
     * @param building the building to save
     * @return the saved building
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Building saveBuilding(Building building) {
        validateBuilding(building);

        Building saved = buildingRepository.save(building);
        if (building.getId() == null) {
            notificationService.sendNotification(
                    "created building \"" + saved.getName() + "\" in net \"" + saved.getNet().getName() + "\"",
                    building.getNet().getMembers(),
                    RefetchEntityType.BUILDING,
                    saved.getId(),
                    RefetchActionType.CREATE
            );
        }
        return saved;
    }

    /**
     * update a building
     *
     * @param id the building id to update
     * @param updated the new building data to save. The building must exist.
     * @return the updated building
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Building updateBuilding(Long id, Building updated) {
        Building current = getBuilding(id);
        current.setName(updated.getName());
        current.setDescription(updated.getDescription());
        current.setAddress(updated.getAddress());
        current.setNet(updated.getNet());
        validateBuilding(current);
        Building saved = buildingRepository.save(current);

        notificationService.sendNotification(
                "updated building \"" + saved.getName() + "\" in net \"" + saved.getNet().getName() + "\"",
                saved.getNet().getMembers(),
                RefetchEntityType.BUILDING,
                saved.getId(),
                RefetchActionType.UPDATE
        );

        return saved;
    }

    /**
     * add a new room to a building
     *
     * @param buildingId the building id to add the room to
     * @param room the new room to create
     * @return the updated building
     */
    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN')")
    public Building addNewRoomToBuilding(Long buildingId, Room room) {
        Building building = getBuilding(buildingId);
        room.setBuilding(building);
        Room updatedRoom = roomService.saveRoom(room);
        building.getRooms().add(updatedRoom);
        Building saved = buildingRepository.save(building);

        notificationService.sendNotification(
                "added room \"" + room.getName() + "\" to building \"" + building.getName() + "\" in net \"" + building.getNet().getName() + "\"",
                building.getNet().getMembers(),
                RefetchEntityType.BUILDING,
                building.getId(),
                RefetchActionType.UPDATE
        );

        return saved;
    }

    /**
     * remove a new room from a building
     *
     * @param buildingId the building id to remove the room from
     * @param roomId the room id to delete
     * @return the updated building
     */
    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN')")
    public Building removeRoomFromBuilding(Long buildingId, Long roomId) {
        Building building = getBuilding(buildingId);
        Room room = roomService.getRoom(roomId);

        if (!building.getRooms().contains(room)) {
            throw new InvalidEntityException("Room is not in the building");
        }

        building.getRooms().remove(room);
        roomRepository.delete(room);
        Building saved =  buildingRepository.save(building);
        notificationService.sendNotification(
                "removed room \"" + room.getName() + "\" to building \"" + building.getName() + "\" in net \"" + building.getNet().getName() + "\"",
                building.getNet().getMembers(),
                RefetchEntityType.BUILDING,
                building.getId(),
                RefetchActionType.UPDATE
        );
        return saved;
    }


    /**
     * delete a building
     *
     * @param id the building id to delete
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public void deleteBuilding(Long id) {
        Building building = getBuilding(id);
        notificationService.sendNotification(
                "deleted building \"" + building.getName() + "\" in net \"" + building.getNet().getName() + "\"",
                building.getNet().getMembers(),
                RefetchEntityType.BUILDING,
                building.getId(),
                RefetchActionType.DELETE
        );
        buildingRepository.delete(building);
    }

    private void validateBuilding(Building building) {
        validateCondition(building != null, "Building must not be null");
        validateCondition(building.getName() != null, "Name must not be null");
        validateCondition(!building.getName().isEmpty(), "Name must not be empty");
        validateCondition(building.getAddress() != null, "Building address must not be null");
        validateCondition(!building.getAddress().isEmpty(), "Building address must not be empty");
    }

    private void validateCondition(boolean condition, String message) {
        if (!condition) {
            throw new InvalidEntityException(message);
        }
    }
}
