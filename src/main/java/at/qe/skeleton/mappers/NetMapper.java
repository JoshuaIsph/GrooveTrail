package at.qe.skeleton.mappers;

import at.qe.skeleton.model.ModeConfig;
import at.qe.skeleton.model.ModeType;
import at.qe.skeleton.model.Net;
import at.qe.skeleton.dtos.*;

import org.springframework.stereotype.Component;

@Component
public class NetMapper implements DTOMapper<Net, NetDTO>{
    private final CurrentModeConfigMapper currentModeConfigMapper;
    private final ModeConfigMapper modeConfigMapper;

    public NetMapper(CurrentModeConfigMapper currentModeConfigMapper, ModeConfigMapper modeConfigMapper) {
        this.currentModeConfigMapper = currentModeConfigMapper;
        this.modeConfigMapper = modeConfigMapper;
    }

    public NetDTO mapTo(Net net) {
        return new NetDTO(
                net.getId(),
                net.getName(),
                modeConfigMapper.mapTo(net.getModeConfig()),
                currentModeConfigMapper.mapTo(net.getModeConfig())
        );
    }

    @Override
    public Net mapFrom(NetDTO dto) {
        Net net = new Net();
        net.setName(dto.name());
        net.setModeConfig(currentModeConfigMapper.mapFrom(dto.currentModeConfig()));
        return net;
    }

    public Net mapFromCreate(NetCreateDTO dto) {
        ModeConfig config = new ModeConfig();
        config.setActiveMode(ModeType.DEFAULT);
        Net net = new Net();
        net.setName(dto.name());
        net.setModeConfig(config);
        return net;
    }
}
