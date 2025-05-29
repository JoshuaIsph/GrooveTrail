package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SensorStationDTO;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.services.RaspberryService;
import at.qe.skeleton.services.RoomService;
import org.springframework.stereotype.Service;

import java.util.Objects;


@Service
public class SensorStationMapper implements DTOMapper<SensorStation, SensorStationDTO> {

    private final RaspberryService raspberryService;
    private final RoomService roomService;

    public SensorStationMapper(RaspberryService raspberryService, RoomService roomService) {
        this.raspberryService = raspberryService;
        this.roomService = roomService;
    }

    @Override
    public SensorStationDTO mapTo(SensorStation sensorStation) {
        return new SensorStationDTO(
                sensorStation.getId(),
                sensorStation.getMacAddress(),
                sensorStation.getRaspberry().getId(),
                sensorStation.getRoom().getId()
        );
    }

    @Override
    public SensorStation mapFrom(SensorStationDTO dto) {
        if (null == dto) {
            return null;
        }

        SensorStation station = new SensorStation();
        station.setId(dto.id());
        station.setMacAddress(dto.macAddress());

        station.setRaspberry(raspberryService.getRaspberry(dto.raspberryId()));
        Room room = roomService.getRoom(dto.roomId());
        if (room.getSensorStation() != null && !Objects.equals(room.getSensorStation().getId(), dto.id())) {
            throw new InvalidEntityException("Room already has a sensor station");
        }
        station.setRoom(room);
        return station;
    }
}