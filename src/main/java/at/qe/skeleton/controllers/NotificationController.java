package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.NetDTO;
import at.qe.skeleton.dtos.NotificationDTO;
import at.qe.skeleton.mappers.NotificationMapper;
import at.qe.skeleton.model.Notification;
import at.qe.skeleton.services.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Notification Controller")
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);
    private final NotificationService notificationService;
    private final NotificationMapper notificationMapper;

    public NotificationController(NotificationService notificationService, NotificationMapper notificationMapper) {
        this.notificationService = notificationService;
        this.notificationMapper = notificationMapper;
    }

    @Operation(summary = "Get notifications by user id", description = "Get all notifications that are meant for a specific recipient.")
    @ApiResponse(responseCode = "200", description = "Recipients notifications returned.")
    @ApiResponse(responseCode = "404", description = "User does not exist.")
    @GetMapping("/by-userId/{userId}")
    public ResponseEntity<List<NotificationDTO>> getNotificationsByRecipientId(@PathVariable Long userId) {
        logger.info("GET all notifications by recipient id");
        List<NotificationDTO> response = notificationService.getNotificationsByRecipientId(userId).stream()
                .map(notificationMapper::mapTo)
                .toList();
        logger.debug("Found {} notifications", response.size());
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get notifications by id", description = "Get notification by ID.")
    @ApiResponse(responseCode = "200", description = "Notification returned.")
    @ApiResponse(responseCode = "404", description = "Notification does not exist.")
    @GetMapping("/{id}")
    public ResponseEntity<NotificationDTO> getNotificationById(@PathVariable Long id) {
        logger.info("GET notification by id");
        NotificationDTO response = notificationMapper.mapTo(notificationService.getNotificationById(id));
        logger.debug("Found notification with id: {}", id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Toggle notification read state by id", description = "Toggle notification read state by id.")
    @ApiResponse(responseCode = "200", description = "Notification updated.")
    @ApiResponse(responseCode = "404", description = "No notification found.")
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<NotificationDTO> toggleNotificationReadById(@PathVariable Long id) {
        logger.info("PATCH notification with id: {}", id);
        NotificationDTO response = notificationMapper.mapTo(notificationService.toggleNotificationReadById(id));
        logger.debug("Updated notification with id: {}", id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Delete a notification", description = "Delete a notification by ID.")
    @ApiResponse(responseCode = "204", description = "Notification deleted.")
    @ApiResponse(responseCode = "404", description = "No notification found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id) {
        logger.info("DELETE notification with id: {}", id);
        notificationService.deleteNotification(id);
        logger.debug("Deleted notification with id: {}", id);
        return ResponseEntity.noContent().build();
    }

}
