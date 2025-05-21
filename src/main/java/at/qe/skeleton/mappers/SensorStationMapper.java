package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SensorStationDTO;
import at.qe.skeleton.model.SensorStation;
import org.springframework.stereotype.Service;


@Service
public class SensorStationMapper implements DTOMapper<SensorStation, SensorStationDTO> {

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
        return station;
    }
}