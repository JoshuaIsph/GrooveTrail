package at.qe.skeleton.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;

import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for the application.
 * Provides centralized exception handling across all controllers.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
        private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

        /**
         * Handle EntityNotFoundException
         */
        @ExceptionHandler(EntityNotFoundException.class)
        public ResponseEntity<CustomErrorResponse> handleEntityNotFoundException(
                        EntityNotFoundException ex, WebRequest request) {
                logger.warn("Entity not found: {}", ex.getMessage());

                CustomErrorResponse customErrorResponse = new CustomErrorResponse(
                                HttpStatus.NOT_FOUND.value(),
                                ex.getMessage(),
                                request.getDescription(false));

                return new ResponseEntity<>(customErrorResponse, HttpStatus.NOT_FOUND);
        }

        /**
         * Handle EntityInUseException
         */
        @ExceptionHandler(EntityInUseException.class)
        public ResponseEntity<CustomErrorResponse> handleEntityInUseException(
                        EntityInUseException ex, WebRequest request) {
                logger.warn("Entity in use: {}", ex.getMessage());

                CustomErrorResponse customErrorResponse = new CustomErrorResponse(
                                HttpStatus.CONFLICT.value(),
                                ex.getMessage(),
                                request.getDescription(false));

                return new ResponseEntity<>(customErrorResponse, HttpStatus.CONFLICT);
        }

        /**
         * Handle InvalidEntityException
         */
        @ExceptionHandler(InvalidEntityException.class)
        public ResponseEntity<CustomErrorResponse> handleInvalidEntityException(
                        InvalidEntityException ex, WebRequest request) {
                logger.error("Invalid entity: {}", ex.getMessage());

                CustomErrorResponse errorResponse = new CustomErrorResponse(
                                HttpStatus.BAD_REQUEST.value(),
                                ex.getMessage(),
                                request.getDescription(false));

                return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        /**
         * Handle AccessDeniedException
         */
        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<CustomErrorResponse> handleAccessDeniedException(
                        AccessDeniedException ex, WebRequest request) {
                logger.warn("Access denied: {}", ex.getMessage());

                CustomErrorResponse errorResponse = new CustomErrorResponse(
                                HttpStatus.FORBIDDEN.value(),
                                ex.getMessage(),
                                request.getDescription(false));

                return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
        }

        /**
         * Handle UnauthorizedAccessException
         */
        @ExceptionHandler(UnauthorizedAccessException.class)
        public ResponseEntity<CustomErrorResponse> handleUnauthorizedAccessException(
                        UnauthorizedAccessException ex, WebRequest request) {
                logger.warn("Unauthorized access: {}", ex.getMessage());

                CustomErrorResponse errorResponse = new CustomErrorResponse(
                                HttpStatus.UNAUTHORIZED.value(),
                                ex.getMessage(),
                                request.getDescription(false));

                return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
        }

        /**
         * Handle UsernameDuplicateException
         */
        @ExceptionHandler(UsernameDuplicateException.class)
        public ResponseEntity<CustomErrorResponse> handleUsernameDuplicateException(
                        UsernameDuplicateException ex, WebRequest request) {
                logger.warn("Username duplicate: {}", ex.getMessage());

                CustomErrorResponse errorResponse = new CustomErrorResponse(
                                HttpStatus.CONFLICT.value(),
                                ex.getMessage(),
                                request.getDescription(false));

                return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
        }

        /**
         * Handle DateTimeParseException
         */
        @ExceptionHandler(DateTimeParseException.class)
        public ResponseEntity<CustomErrorResponse> handleDateTimeParseException(
                        DateTimeParseException ex, WebRequest request) {
                logger.error("Date time parse exception: {}", ex.getMessage());

                CustomErrorResponse errorResponse = new CustomErrorResponse(
                                HttpStatus.BAD_REQUEST.value(),
                                "Invalid time format: " + ex.getMessage(),
                                request.getDescription(false));

                return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        /**
         * Handle validation exceptions
         */
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, String>> handleValidationExceptions(
                        MethodArgumentNotValidException ex) {
                Map<String, String> errors = new HashMap<>();
                ex.getBindingResult().getAllErrors().forEach((error) -> {
                        String fieldName = ((FieldError) error).getField();
                        String errorMessage = error.getDefaultMessage();
                        errors.put(fieldName, errorMessage);
                        logger.error("Validation error for field '{}': {}", fieldName, errorMessage);
                });
                return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        /**
         * Handle all other exceptions
         */
        @ExceptionHandler(Exception.class)
        public ResponseEntity<?> handleGlobalException(Exception ex, WebRequest request) {
                logger.error("Unhandled exception occurred", ex);

                String contentType = request.getHeader("Accept");

                if (contentType != null && contentType.contains("text/event-stream")) {
                        logger.warn("Suppressing error response for SSE stream: {}", ex.getMessage());
                        return null;
                }

                CustomErrorResponse errorResponse = new CustomErrorResponse(
                                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                "An unexpected error occurred",
                                request.getDescription(false));

                return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        /**
         * Handle Spring's ResponseStatusException
         */
        @ExceptionHandler(ResponseStatusException.class)
        public ResponseEntity<CustomErrorResponse> handleResponseStatusException(
                        ResponseStatusException ex, WebRequest request) {
                logger.warn("Response status exception: {}", ex.getMessage());

                CustomErrorResponse errorResponse = new CustomErrorResponse(
                                ex.getStatusCode().value(),
                                ex.getReason(),
                                request.getDescription(false));

                return new ResponseEntity<>(errorResponse, ex.getStatusCode());
        }

        /**
         * Handle Spring Security's AccessDeniedException
         */
        @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
        public ResponseEntity<CustomErrorResponse> handleSecurityAccessDeniedException(
                        org.springframework.security.access.AccessDeniedException ex, WebRequest request) {
                logger.warn("Security access denied: {}", ex.getMessage());

                CustomErrorResponse errorResponse = new CustomErrorResponse(
                                HttpStatus.FORBIDDEN.value(),
                                "Access denied: " + ex.getMessage(),
                                request.getDescription(false));

                return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
        }

        /**
         * Handle Jakarta Persistence EntityNotFoundException
         */
        @ExceptionHandler(jakarta.persistence.EntityNotFoundException.class)
        public ResponseEntity<CustomErrorResponse> handleJakartaEntityNotFoundException(
                        jakarta.persistence.EntityNotFoundException ex, WebRequest request) {
                logger.warn("Entity not found: {}", ex.getMessage());

                CustomErrorResponse errorResponse = new CustomErrorResponse(
                                HttpStatus.NOT_FOUND.value(),
                                ex.getMessage(),
                                request.getDescription(false));

                return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        }

        /**
         * Handle MissingServletRequestParameterException
         */
        @ExceptionHandler(org.springframework.web.bind.MissingServletRequestParameterException.class)
        public ResponseEntity<CustomErrorResponse> handleMissingServletRequestParameter(
                        org.springframework.web.bind.MissingServletRequestParameterException ex, WebRequest request) {
                logger.warn("Missing request parameter: {}", ex.getMessage());

                CustomErrorResponse errorResponse = new CustomErrorResponse(
                                HttpStatus.BAD_REQUEST.value(),
                                "Required parameter '" + ex.getParameterName() + "' is missing",
                                request.getDescription(false));

                return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        @ExceptionHandler(RaspberryNotReachableException.class)
        public ResponseEntity<CustomErrorResponse> handleRaspberryNotReachableException(
                        RaspberryNotReachableException ex, WebRequest request) {
                logger.error("Raspberry not reachable: {}", ex.getMessage());

                CustomErrorResponse errorResponse = new CustomErrorResponse(
                                HttpStatus.SERVICE_UNAVAILABLE.value(),
                                "Raspberry not reachable: " + ex.getMessage(),
                                request.getDescription(false));

                return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        }
}