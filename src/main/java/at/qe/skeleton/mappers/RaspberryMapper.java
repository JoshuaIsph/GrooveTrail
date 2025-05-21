package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.RaspberryDTO;
import at.qe.skeleton.model.Raspberry;
import at.qe.skeleton.services.ClusterService;
import org.springframework.stereotype.Service;


@Service
public class RaspberryMapper implements DTOMapper<Raspberry, RaspberryDTO> {

    private final SensorStationMapper sensorStationMapper;
    private final ClusterService clusterService;

    public RaspberryMapper(SensorStationMapper sensorStationMapper, ClusterService clusterService) {
        this.sensorStationMapper = sensorStationMapper;
        this.clusterService = clusterService;
    }

    @Override
    public RaspberryDTO mapTo(Raspberry raspberry) {
        return new RaspberryDTO(
                raspberry.getId(),
                raspberry.getCluster().getId(),
                raspberry.getAddress(),
                raspberry.getSensorStations().stream().map(sensorStationMapper::mapTo).toList()
        );
    }

    @Override
    public Raspberry mapFrom(RaspberryDTO dto) {
        if (null == dto) {
            return null;
        }
        Raspberry raspberry = new Raspberry();
        raspberry.setId(dto.id());
        raspberry.setAddress(dto.ipAddress());
        raspberry.setCluster(clusterService.getCluster(dto.clusterId()));
        return raspberry;
    }
}