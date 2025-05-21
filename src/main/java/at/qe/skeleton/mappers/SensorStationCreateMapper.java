package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.RaspberryService;
import at.qe.skeleton.services.RoomService;
import org.springframework.stereotype.Service;

@Service
public class SensorStationCreateMapper implements DTOMapper<SensorStation, SensorStationCreateDTO> {
    private final RaspberryService raspberryService;
    private final RoomService roomService;

    public SensorStationCreateMapper(RaspberryService raspberryService, RoomService roomService) {
        this.raspberryService = raspberryService;
        this.roomService = roomService;
    }

    @Override
    public SensorStationCreateDTO mapTo(SensorStation entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public SensorStation mapFrom(SensorStationCreateDTO dto) {
        SensorStation station = new SensorStation();
        station.setMacAddress(dto.macAddress());
        station.setRaspberry(raspberryService.getRaspberry(dto.raspberryId()));
        Room room = roomService.getRoom(dto.roomId());
        if (room.getSensorStation() != null) {
            throw new InvalidEntityException("Room already has a sensor station");
        }
        station.setRoom(room);
        return station;
    }
}