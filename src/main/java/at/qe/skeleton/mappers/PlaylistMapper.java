package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.dtos.SongDTO;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.services.UserxService;
import org.springframework.stereotype.Service;

@Service
public class PlaylistMapper implements DTOMapper<Playlist, PlaylistDTO> {
    private final SongMapper songMapper;
    private final UserxService userxService;

    public PlaylistMapper(SongMapper songMapper, UserxService userxService) {
        this.songMapper = songMapper;
        this.userxService = userxService;
    }

    @Override
    public PlaylistDTO mapTo(Playlist entity) {
        if (entity == null) {
            return null;
        }
        boolean isOwnedByCurrentUser = entity.getOwner() != null
                && entity.getOwner().equals(userxService.getAuthenticatedUser());

        return new PlaylistDTO(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                isOwnedByCurrentUser,
                entity.getState(),
                entity.getSongs().stream()
                        .map(song -> new SongDTO(
                                song.getId(),
                                song.getName(),
                                song.getArtist(),
                                song.getDuration(),
                                song.getPath(),
                                song.getPlaylist().getId(),
                                song.getUserx() != null ? song.getUserx().getId() : null))
                        .toList()
        );
    }

    @Override
    public Playlist mapFrom(PlaylistDTO dto) {
        if (dto == null) {
            return null;
        }
        Playlist playlist = new Playlist();
        playlist.setId(dto.id());
        playlist.setName(dto.name());
        playlist.setDescription(dto.description());
        playlist.setState(dto.state());
        if (dto.songs() != null) {
            playlist.setSongs(dto.songs().stream().map(songMapper::mapFrom).toList());
        }
        return playlist;
    }
}
