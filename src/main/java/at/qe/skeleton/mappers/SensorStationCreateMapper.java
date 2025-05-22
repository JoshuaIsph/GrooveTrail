package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.InvalidEntityException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.ModeConfigService;
import at.qe.skeleton.services.RaspberryService;
import at.qe.skeleton.services.RoomService;
import org.springframework.stereotype.Service;

@Service
public class SensorStationCreateMapper implements DTOMapper<SensorStation, SensorStationCreateDTO> {
    private final RaspberryService raspberryService;
    private final RoomService roomService;
    private final ModeConfigService modeConfigService;

    public SensorStationCreateMapper(RaspberryService raspberryService, RoomService roomService, ModeConfigService modeConfigService) {
        this.raspberryService = raspberryService;
        this.roomService = roomService;
        this.modeConfigService = modeConfigService;
    }

    @Override
    public SensorStationCreateDTO mapTo(SensorStation entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public SensorStation mapFrom(SensorStationCreateDTO dto) {
        SensorStation station = new SensorStation();
        station.setMacAddress(dto.macAddress());
        Raspberry raspberry = raspberryService.getRaspberry(dto.raspberryId());
        Cluster cluster = raspberry.getCluster();
        station.setRaspberry(raspberry);
        Room room = roomService.getRoom(dto.roomId());
        ModeConfig roomConfig = room.getModeConfig();
        roomConfig.setParent(cluster.getModeConfig());

        if (room.getSensorStation() != null) {
            throw new InvalidEntityException("Room already has a sensor station");
        }
        station.setRoom(room);
        return station;
    }
}