package at.qe.skeleton.dtos;

import at.qe.skeleton.model.State;

import java.util.List;

public record PlaylistDTO(
        Long id,
        String name,
        String description,
        Boolean isOwnedByUser,
        State state,
        List<SongDTO> songs
)
{}
