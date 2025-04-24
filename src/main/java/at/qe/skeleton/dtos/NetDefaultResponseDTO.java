package at.qe.skeleton.dtos;

public record NetDefaultResponseDTO(
        Long id,
        String name
) implements NetResponseDTO {}