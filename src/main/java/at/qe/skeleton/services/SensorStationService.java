package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.repositories.SensorStationRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SensorStationService {

    private final SensorStationRepository sensorStationRepository;
    private final RaspberryService raspberryService;
    private final NotificationService notificationService;

    public SensorStationService(SensorStationRepository sensorStationRepository, RaspberryService raspberryService,
            NotificationService notificationService) {
        this.sensorStationRepository = sensorStationRepository;
        this.raspberryService = raspberryService;
        this.notificationService = notificationService;
    }

    /**
     * Get a SensorStation by id
     *
     * @param id the ID of the SensorStation
     * @return the SensorStation if found
     */
    public SensorStation getSensorStation(Long id) {
        return sensorStationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("SensorStation not found with id: " + id));
    }

    /**
     * get all SensorStations
     *
     * @return all existing SensorStations
     */
    public List<SensorStation> getAllSensorStations() {
        return sensorStationRepository.findAll();
    }

    /**
     * Save a SensorStation
     *
     * @param station the SensorStation to save
     * @return the saved SensorStation
     */
    public SensorStation saveSensorStation(SensorStation station) {
        validateSensorStation(station);
        return sensorStationRepository.save(station);
    }

    /**
     * Update a SensorStation
     *
     * @param id      the id of the SensorStation to update
     * @param updated the data to update the SensorStation to
     * @return the updated SensorStation
     */
    @PreAuthorize("hasAnyAuthority('SYSTEM_ADMIN', 'NET_ADMIN')")
    public SensorStation updateSensorStation(Long id, SensorStation updated) {
        validateSensorStation(updated);
        SensorStation existing = getSensorStation(id);
        existing.setRaspberry(updated.getRaspberry());
        existing.setRoom(updated.getRoom()); // TODO check for consistency issues.
        existing.setMacAddress(updated.getMacAddress());
        notificationService.notifyCluster(List.of(existing.getRaspberry().getCluster()));
        return saveSensorStation(existing);
    }

    /**
     * delete a SensorStation
     *
     * @param id the SensorStation id to delete
     */
    @PreAuthorize("hasAuthority('SYSTEM_ADMIN')")
    public void deleteSensorStation(Long id) {
        SensorStation station = getSensorStation(id);
        Room room = station.getRoom();

        notificationService.notifyCluster(List.of(station.getRaspberry().getCluster()));

        if (room.getSensorStation() != null && room.getSensorStation().equals(station)) {
            room.setSensorStation(null);
        }

        sensorStationRepository.delete(station);
    }

    /**
     * Validate a SensorStation
     *
     * @param station the SensorStation to validate
     */
    private void validateSensorStation(SensorStation station) {
        validateCondition(station != null, "Station must not be null");
        validateCondition(station.getRaspberry() != null, "Station must have a Raspberry ID");
        validateCondition(station.getRoom() != null, "Station must have a Room ID");
        validateCondition(station.getMacAddress() != null, "Station must have a MAC address");
        validateCondition(!station.getMacAddress().isEmpty(), "Station must have a non-empty MAC address");
        validateCondition(station.getMacAddress().matches("^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})$"),
                "Invalid MAC address format");
    }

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