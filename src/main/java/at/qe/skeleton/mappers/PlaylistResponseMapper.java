package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.PlaylistResponseDTO;
import at.qe.skeleton.dtos.SongResponseDTO;
import at.qe.skeleton.model.Playlist;
import org.springframework.stereotype.Service;

@Service
public class PlaylistResponseMapper implements DTOMapper<Playlist, PlaylistResponseDTO> {
    @Override
    public PlaylistResponseDTO mapTo(Playlist entity) {
        if (entity == null) {
            return null;
        }
        return new PlaylistResponseDTO(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getState(),
                entity.getSongs().stream()
                        .map(song -> new SongResponseDTO(song.getId(), song.getName(), song.getArtist(), song.getDuration(), song.getPath()))
                        .toList()
        );
    }

    @Override
    public Playlist mapFrom(PlaylistResponseDTO dto) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
