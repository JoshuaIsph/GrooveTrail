package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.PlaylistCreateDTO;
import at.qe.skeleton.model.Playlist;
import org.springframework.stereotype.Service;

@Service
public class PlaylistCreateMapper implements DTOMapper<Playlist, PlaylistCreateDTO> {

    @Override
    public PlaylistCreateDTO mapTo(Playlist entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Playlist mapFrom(PlaylistCreateDTO dto) {
        Playlist playlist = new Playlist();
        playlist.setName(dto.name());
        playlist.setDescription(dto.description());
        playlist.setState(dto.state());
        return playlist;
        //throw new UnsupportedOperationException("Not supported yet.");
    }

}
