package at.qe.skeleton.dtos.sse;

public record SSEMessageDTO<T>(
        String type,
        String recipientName,
        T data
) {}