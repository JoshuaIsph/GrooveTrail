package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.exceptions.EntityNotFoundException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.services.PlaylistLookupService;
import org.springframework.stereotype.Service;

@Service
public class NetCreateMapper implements DTOMapper<Net, NetCreateDTO> {

    private final PlaylistLookupService playlistLookupService;

    public NetCreateMapper(PlaylistLookupService playlistLookupService) {
        this.playlistLookupService = playlistLookupService;
    }

    @Override
    public NetCreateDTO mapTo(Net entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Net mapFrom(NetCreateDTO dto) {
        ModeConfig config = new ModeConfig();
        config.setEco(false);
        config.setNightMode(false);

        Net net = new Net();
        net.setName(dto.name());
        net.setModeConfig(config);
        Playlist defaultPlaylist = playlistLookupService.getPlaylist(dto.defaultPlaylistId())
                        .orElseThrow(() -> new EntityNotFoundException("Playlist with ID " + dto.defaultPlaylistId() + " not found"));
        net.setDefaultPlaylist(defaultPlaylist);
        return net;
    }
}