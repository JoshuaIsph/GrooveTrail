package at.qe.skeleton.dtos;

import at.qe.skeleton.model.State;

public record PlaylistCreateDTO(
        String name,
        String description,
        State state
) {}
