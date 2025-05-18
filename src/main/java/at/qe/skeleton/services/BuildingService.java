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

    public BuildingService(BuildingRepository buildingRepository, RoomRepository roomRepository, RoomService roomService) {
        this.buildingRepository = buildingRepository;
        this.roomRepository = roomRepository;
        this.roomService = roomService;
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
     * save a new building
     *
     * @param building the building to save
     * @return the saved building
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Building saveBuilding(Building building) {
        validateBuilding(building);
        return buildingRepository.save(building);
    }

    /**
     * update a building
     *
     * @param id the building id to update
     * @param updated the new building data to save. The building must exist.
     * @return
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Building updateBuilding(Long id, Building updated) {
        Building current = getBuilding(id);
        current.setAddress(updated.getAddress());
        validateBuilding(current);
        return buildingRepository.save(current);
    }

    /**
     * update a building
     *
     * @param buildingId the building id to update
     * @param room the new room to set
     * @return the updated building
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Building addNewRoomToBuilding(Long buildingId, Room room) {
        Building building = getBuilding(buildingId);
        room.setBuilding(building);
        Room updatedRoom = roomService.saveRoom(room);
        building.getRooms().add(updatedRoom);
        return buildingRepository.save(building);
    }

    /**
     * update a building
     *
     * @param buildingId the building id to update
     * @param roomId the new room id to set
     * @return the updated building
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public Building removeRoomFromBuilding(Long buildingId, Long roomId) {
        Building building = getBuilding(buildingId);
        Room room = roomService.getRoom(roomId);

        if (!building.getRooms().contains(room)) {
            throw new InvalidEntityException("Room is not in the building");
        }

        building.getRooms().remove(room);
        roomRepository.delete(room);
        return buildingRepository.save(building);
    }


    /**
     * delete a building
     *
     * @param id the building id to delete
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public void deleteBuilding(Long id) {
        Building building = getBuilding(id);
        buildingRepository.delete(building);
    }

    private void validateBuilding(Building building) {
        validateCondition(building != null, "Building must not be null");
        validateCondition(building.getAddress() != null, "Building address must not be null");
        validateCondition(!building.getAddress().isEmpty(), "Building address must not be empty");
    }

    private void validateCondition(boolean condition, String message) {
        if (!condition) {
            throw new InvalidEntityException(message);
        }
    }
}
