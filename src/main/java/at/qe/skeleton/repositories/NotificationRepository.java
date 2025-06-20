package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Notification;

import java.util.List;

public interface NotificationRepository extends AbstractRepository<Notification, Long> {
    List<Notification> findAllByRecipientId(Long recipientId);
}
