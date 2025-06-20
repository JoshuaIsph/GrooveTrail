package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.NotificationDTO;
import at.qe.skeleton.model.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper implements DTOMapper<Notification, NotificationDTO> {
    public NotificationDTO mapTo(Notification notification) {
        return new NotificationDTO(
                notification.getId(),
                notification.getContent(),
                notification.getRefetchEntityType(),
                notification.getRefetchEntityId(),
                notification.getRefetchActionType(),
                notification.getTimestamp(),
                notification.isRead()
        );
    }

    public Notification mapFrom(NotificationDTO dto) {
        throw new UnsupportedOperationException();
    }
}
