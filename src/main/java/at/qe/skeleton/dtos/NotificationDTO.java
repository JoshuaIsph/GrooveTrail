package at.qe.skeleton.dtos;

import at.qe.skeleton.model.RefetchActionType;
import at.qe.skeleton.model.RefetchEntityType;

import java.sql.Timestamp;

public record NotificationDTO(
        Long id,
        String content,
        RefetchEntityType refetchEntityType,
        Long refetchEntityId,
        RefetchActionType refetchActionType,
        Timestamp timestamp,
        boolean read
){}
