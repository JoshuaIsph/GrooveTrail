package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class RaspberryCreateMapper implements DTOMapper<Raspberry, RaspberryCreateDTO> {

    @Override
    public RaspberryCreateDTO mapTo(Raspberry entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Raspberry mapFrom(RaspberryCreateDTO dto) {
        Raspberry raspberry = new Raspberry();
        raspberry.setAddress(dto.address());
        raspberry.setSensorStations(new ArrayList<>());
        return raspberry;
    }
}