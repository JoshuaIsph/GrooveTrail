package at.qe.skeleton.dtos;

import java.util.List;

public record RaspberrySyncDTO(
        Long clusterId,
        List<RaspberryRoomDTO> rooms,
        PlaylistDTO defaultPlaylist,
        PlaylistDTO currentPlaylist
) {
}
