package at.qe.skeleton.dtos;

import java.util.List;

public record RaspberrySyncDTO(
        Long clusterId,
        List<RoomDTO> rooms,
        PlaylistDTO defaultPlaylist,
        PlaylistDTO currentPlaylist
) {
}
