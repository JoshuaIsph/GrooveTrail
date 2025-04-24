package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.*;
import at.qe.skeleton.model.Playlist;
import org.springframework.stereotype.Service;

@Service
public class PlaylistUpdateMapper {
    public Playlist update(Playlist existing, PlaylistCreateDTO dto) {
        existing.setName(dto.name());
        existing.setDescription(dto.description());
        existing.setState(dto.state());
        return existing;
    }

}
