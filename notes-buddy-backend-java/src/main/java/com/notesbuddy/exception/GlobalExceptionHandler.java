package com.notesbuddy.exception;

import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String message = ex.getMessage();

        if (message != null) {
            if (message.contains("expired") || message.contains("Invalid or expired")
                    || message.contains("Invalid Password")
                    || message.contains("No user exists")
                    || message.contains("authorized")
                    || message.contains("Invalid OTP")
                    || message.contains("No OTP associated")) {
                status = HttpStatus.UNAUTHORIZED;
            }
            if (message.contains("not found")) {
                status = HttpStatus.NOT_FOUND;
            }
            if (message.contains("Security threat") || message.contains("threat")) {
                status = HttpStatus.BAD_REQUEST;
            }
        }

        return buildResponse(status, message);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
    }

    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of(
                "statusCode", status.value(),
                "message", message,
                "timestamp", Instant.now().toString()
        ));
    }
}
