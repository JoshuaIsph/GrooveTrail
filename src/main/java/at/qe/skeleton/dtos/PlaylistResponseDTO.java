package at.qe.skeleton.dtos;

import at.qe.skeleton.model.State;

import java.util.List;

public record PlaylistResponseDTO (
        Long id,
        String name,
        String description,
        State state,
        List<SongResponseDTO> songs
)
{}
