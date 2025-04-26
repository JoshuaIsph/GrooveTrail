package at.qe.skeleton.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when an entity is invalid.
 * Uses {@link ResponseStatus} to return status {@code 400 (Bad Request)}
 * when thrown in a Spring REST Controller.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidEntityException extends RuntimeException {
	public InvalidEntityException(String message) {
		super(message);
	}
}