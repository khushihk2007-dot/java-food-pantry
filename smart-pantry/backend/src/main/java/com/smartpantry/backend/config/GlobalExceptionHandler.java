package com.smartpantry.backend.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.DateTimeException;
import java.util.Map;

/**
 * Centralized exception handler for all REST controllers.
 * Converts validation and request-parsing errors into clean JSON messages
 * without exposing internal stack traces.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Handles @Valid Bean Validation failures (HTTP 400)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getAllErrors().stream()
            .findFirst()
            .map(err -> err.getDefaultMessage())
            .orElse("Invalid request data.");
        return ResponseEntity.badRequest().body(Map.of("error", message));
    }

    // Handles malformed JSON, invalid LocalDate strings, or invalid number/boolean types (HTTP 400)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadableMessage(HttpMessageNotReadableException ex) {
        Throwable rootCause = ex.getMostSpecificCause();
        String topMessage = ex.getMessage() != null ? ex.getMessage() : "";
        if (rootCause instanceof DateTimeException || topMessage.contains("LocalDate")) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid date format. Please use YYYY-MM-DD."));
        }
        return ResponseEntity.badRequest()
            .body(Map.of("error", "Invalid request body. Please check your input values."));
    }

    // Handles invalid URL path or query parameter types like /api/pantry/abc (HTTP 400)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.badRequest()
            .body(Map.of("error", "Invalid value for parameter '" + ex.getName() + "'."));
    }

    // Handles unexpected server errors safely without exposing stack traces (HTTP 500)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGenericException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("error", "An unexpected server error occurred."));
    }
}
