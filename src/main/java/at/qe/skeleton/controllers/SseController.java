package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.sse.PlaybackStateDTO;
import at.qe.skeleton.exceptions.AccessDeniedException;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.SseService;
import at.qe.skeleton.services.UserxService;
import io.swagger.v3.oas.annotations.Operation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.security.Principal;

@RestController
@RequestMapping("/api/stream")
public class SseController {
    private static final Logger logger = LoggerFactory.getLogger(SseController.class);


    private final SseService sseService;
    private final UserxService userxService;

    public SseController(SseService sseService, UserxService userxService) {
        this.sseService = sseService;
        this.userxService = userxService;
    }

    @Operation(summary = "Subscribe to a notification stream", description = "Subscribe to a notification stream.")
    @PreAuthorize("isAuthenticated()")
    @GetMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<SseEmitter> subscribe(Principal principal) {
        String username = principal.getName();

        try {
            if (sseService.isAlreadySubscribed(username)) {
                logger.warn("Duplicate SSE subscription attempt by {}", username);
                return ResponseEntity.status(HttpStatus.CONFLICT).build(); // 409 Conflict
            }

            SseEmitter emitter = sseService.subscribe(username);
            logger.info("SSE subscription from user: {}", username);
            return ResponseEntity.ok(emitter);

        } catch (AccessDeniedException e) {
            logger.warn("Access denied for SSE subscription of user {}: {}", username, e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception e) {
            logger.error("Unexpected error during SSE subscription from user: {}", username, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Fake Method for generation of PlaybackStateDTO for the frontend types
    // the dto is actually sent as text stream via SSE
    @GetMapping("/dummy/playback-state")
    public ResponseEntity<PlaybackStateDTO> getPlaybackState() {
        return ResponseEntity.ok(null);
    }


}
