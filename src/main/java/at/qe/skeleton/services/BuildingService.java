package at.qe.skeleton.services;

import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.BuildingRepository;
import at.qe.skeleton.repositories.RoomRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class BuildingService {
    private final BuildingRepository buildingRepository;
    private final RoomRepository roomRepository;

    public BuildingService(BuildingRepository buildingRepository, RoomRepository roomRepository) {
        this.buildingRepository = buildingRepository;
        this.roomRepository = roomRepository;
    }

    /**
     * Get a specific building by its ID
     *
     * @param id the building ID
     * @return the building if found
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_USER')")
    public Optional<Building> getBuilding(long id) {
        return buildingRepository.findById(id);
    }

    /**
     * Get all buildings
     *
     * @return list of all buildings
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN') or hasAuthority('NET_USER')")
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
    public Building addRoomToBuilding(Long buildingId, Long roomId) {
        Building building = buildingRepository.findById(buildingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Playlist not found"));
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Song not found"));

        room.setBuilding(building);
        roomRepository.save(room);

        if (!building.getRooms().contains(room)) {
            building.getRooms().add(room);
        }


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
        Building building = buildingRepository.findById(buildingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Playlist not found"));
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Song not found"));

        if (!building.getRooms().contains(room)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Song is not in the playlist");
        }

        building.getRooms().remove(room);
        roomRepository.delete(room);
        return buildingRepository.save(building);
    }


    /**
     * update a building
     *
     * @param id the building id to update
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public void deleteBuilding(Long id) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Net with ID " + id + " not found"));

        buildingRepository.delete(building);
    }
}
