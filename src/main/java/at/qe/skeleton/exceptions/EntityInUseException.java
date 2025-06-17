package at.qe.skeleton.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when an entity is not found.
 * Uses {@link ResponseStatus} to return status {@code 404 (Not Found)}
 * when thrown in a Spring REST Controller.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class EntityInUseException extends RuntimeException {
    public EntityInUseException(String message) {
        super(message);
    }
}