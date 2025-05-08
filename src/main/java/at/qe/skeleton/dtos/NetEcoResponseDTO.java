package at.qe.skeleton.dtos;

public record NetEcoResponseDTO(
        Long id,
        String name,
        long timeout
) implements NetResponseDTO {}

