package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.*;
import org.springframework.stereotype.Service;

@Service
public class NetCreateMapper implements DTOMapper<Net, NetCreateDTO> {

    @Override
    public NetCreateDTO mapTo(Net entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Net mapFrom(NetCreateDTO dto) {
        ModeConfig config = new ModeConfig();
        config.setActiveMode(ModeType.DEFAULT);
        Net net = new Net();
        net.setName(dto.name());
        net.setModeConfig(config);
        return net;
    }

}
