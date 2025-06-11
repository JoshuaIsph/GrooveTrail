package at.qe.skeleton.dtos;

import java.sql.Timestamp;

public record NotificationDTO(
        Long id,
        String content,
        Timestamp timestamp,
        boolean read
){}
