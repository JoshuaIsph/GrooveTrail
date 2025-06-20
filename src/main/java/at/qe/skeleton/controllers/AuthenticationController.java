/**
 * Spring configuration for web security.
 * <p>
 * This class is part of the skeleton project provided for students of the
 * course "Software Engineering" offered by Innsbruck University.
 */

package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.LoginRequestDTO;
import at.qe.skeleton.dtos.LoginResponseDTO;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.AuthenticationService;
import at.qe.skeleton.services.SseService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/authentication")
public class AuthenticationController {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationController.class);

    private final AuthenticationService authenticationService;
    private final SseService sseService;

    @Autowired
    public AuthenticationController(AuthenticationService authenticationService, SseService sseService) {
        this.authenticationService = authenticationService;
        this.sseService = sseService;
    }

    /**
     * Authenticates a user and returns a JWT token.
     *
     * @param loginRequest the login request containing the username and password
     * @return the JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> authenticateUser(@Valid @RequestBody LoginRequestDTO loginRequest, HttpServletResponse response) {
        logger.info("Authenticating user: {}", loginRequest.username());
        Authentication authentication = authenticationService.authenticateLoginRequest(loginRequest.username(), loginRequest.password());
        String token = authenticationService.generateToken(authentication);
        logger.debug("Generated token for user: {}", loginRequest.username());

        ResponseCookie cookie = ResponseCookie.from("jwt", token)
                .httpOnly(true)
                .secure(false) // Set to true in production
                .sameSite("Lax")
                .path("/")
                .maxAge(java.time.Duration.ofHours(1))
                .build();

        logger.debug("Setting JWT cookie: {}", cookie);

        response.addHeader(org.springframework.http.HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok(new LoginResponseDTO(token));
    }

    /**
     * Unauthenticate user
     *
     * @return nothing
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> unauthenticateUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Userx user = (Userx) auth.getPrincipal();
        logger.info("Unauthenticating user: {}", user.getUsername());
        sseService.unsubscribe(user.getUsername());
        return ResponseEntity.noContent().build();
    }
}
