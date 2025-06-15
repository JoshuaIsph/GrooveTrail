package at.qe.skeleton.controllers;

import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.SseService;
import at.qe.skeleton.services.UserxService;
import io.swagger.v3.oas.annotations.Operation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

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
    @GetMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        try {
            SseEmitter emitter = sseService.subscribe(username);
            logger.info("SSE subscription from user: {}", username);
            return emitter;
        } catch (Exception e) {
            logger.error("Error while subscribing user: {}", username, e);
            return null;
        }
    }


}
