package com.iliasbolan.userservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import java.util.HashMap;
import java.util.Map;

/**
 * Global Exception Handler to intercept and process exceptions thrown by any Controller.
 * <p>
 * This class uses the {@link ControllerAdvice} annotation to apply exception handling logic
 * across the entire application. It transforms raw Java exceptions into structured,
 * user-friendly JSON responses with appropriate HTTP status codes.
 * </p>
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles validation errors triggered when input data fails {@code @Valid} checks.
     * <p>
     * For example, if a request body is missing a required field or has an invalid email format,
     * this method captures the errors and returns a map where the key is the field name
     * and the value is the specific error message.
     * </p>
     *
     * @param ex The exception containing the validation results.
     * @return A {@link ResponseEntity} containing a map of field-specific errors and a 400 Bad Request status.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }

    /**
     * Handles standard runtime exceptions, typically used for business logic errors.
     * <p>
     * This catches exceptions manually thrown by the service layer (e.g., "User not found",
     * "Task already exists", "Invalid password"). It returns the exception message directly
     * to the client with a 400 Bad Request status.
     * </p>
     *
     * @param ex The runtime exception thrown by the application.
     * @return A {@link ResponseEntity} containing the error message and a 400 Bad Request status.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntime(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }

    /**
     * Fallback handler for any unexpected exceptions not caught by specific handlers.
     * <p>
     * This ensures that if a system crash, null pointer, or database connection error occurs,
     * the client receives a generic "Internal Server Error" message instead of a raw stack trace.
     * </p>
     *
     * @param ex The unexpected exception.
     * @return A {@link ResponseEntity} containing a generic error message and a 500 Internal Server Error status.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneral(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "An unexpected error occurred."));
    }
}