package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SongDTO;
import at.qe.skeleton.dtos.SongIdListDTO;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.UserxRepository;
import at.qe.skeleton.services.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SongMapper implements DTOMapper<Song, SongDTO> {

    private final SongService songService;
    private final PlaylistRepository playlistRepository;
    private final UserxRepository userxRepository;

    @Autowired
    public SongMapper(SongService songService, PlaylistRepository playlistRepository, UserxRepository userxRepository) { this.songService = songService;
        this.playlistRepository = playlistRepository;
        this.userxRepository = userxRepository;
    }

    @Override
    public SongDTO mapTo(Song entity) {
        if (entity == null) {
            return null;
        }

        return new SongDTO(
            entity.getId(),
            entity.getName(),
            entity.getArtist(),
            entity.getDuration(),
            entity.getPath(),
            entity.getUserx() != null ? entity.getUserx().getId() : null
        );
    }

    @Override
    public Song mapFrom(SongDTO dto) {
        if (dto == null) {
            return null;
        }

        Song song;
        if (dto.id() != null) {
            song = songService.loadSong(dto.id()).orElse(new Song());
        } else {
            song = new Song();
        }

        song.setName(dto.title());
        song.setArtist(dto.artist());
        song.setDuration(dto.duration());
        song.setPath(dto.path());

        if (dto.userId() != null) {
            userxRepository.findById(dto.userId())
                    .ifPresent(song::setUserx);
        }
        //todo should this be handled by the service or directly in the mapper?

        return song;
    }

    public List<Long> mapFromSongIdListDTO(SongIdListDTO dto) {
        if (dto == null) {
            return null;
        }

        return new ArrayList<>(dto.songIds);
    }


}
