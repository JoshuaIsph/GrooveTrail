package at.qe.skeleton.mappers;

import at.qe.skeleton.model.Net;
import at.qe.skeleton.dtos.*;

import at.qe.skeleton.services.NetService;
import at.qe.skeleton.services.PlaylistService;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class NetMapper implements DTOMapper<Net, NetDTO>{
    private final ModeConfigMapper modeConfigMapper;
    private final PlaylistMapper playlistMapper;
    private final UserxMapper userxMapper;

    public NetMapper(ModeConfigMapper modeConfigMapper, PlaylistMapper playlistMapper, UserxMapper userxMapper) {
        this.modeConfigMapper = modeConfigMapper;
        this.userxMapper = userxMapper;
        this.playlistMapper = playlistMapper;
    }

    public NetDTO mapTo(Net net) {
        return new NetDTO(
                net.getId(),
                net.getName(),
                modeConfigMapper.mapTo(net.getModeConfig()),
                playlistMapper.mapTo(net.getDefaultPlaylist()),
                playlistMapper.mapTo(net.getCurrentPlaylist())
        );
    }

    public NetWithMembersDTO mapToWithMembers(Net net) {
        return new NetWithMembersDTO(
                net.getId(),
                net.getName(),
                net.getMembers().stream().map(userxMapper::mapTo).toList()
        );
    }

    @Override
    public Net mapFrom(NetDTO dto) {
        Net net = new Net();
        net.setId(dto.id());
        net.setName(dto.name());
        net.setDefaultPlaylist(playlistMapper.mapFrom(dto.defaultPlaylist()));
        net.setCurrentPlaylist(playlistMapper.mapFrom(dto.currentPlaylist()));
        net.setModeConfig(modeConfigMapper.mapFrom(dto.modeConfig()));
        return net;
    }
}
