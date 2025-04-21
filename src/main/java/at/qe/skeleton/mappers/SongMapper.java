package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SongDTO;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.services.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SongMapper implements DTOMapper<Song, SongDTO> {

    private final SongService songService;

    @Autowired
    public SongMapper(SongService songService) { this.songService = songService; }

    @Override
    public SongDTO mapTo(Song entity) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public Song mapFrom(SongDTO dto) {
        throw new UnsupportedOperationException("Not implemented yet");
    }


}
