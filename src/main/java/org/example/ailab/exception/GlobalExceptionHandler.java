package org.example.ailab.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleAll(Exception ex) {
        Map<String, String> error = Map.of(
                "error",   ex.getMessage(),
                "status",  "503",
                "message", "AI service currently unavailable"
        );
        return ResponseEntity.status(503).body(error);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
        Map<String, String> error = Map.of(
                "error",   ex.getMessage(),
                "status",  "400",
                "message", "Bad request"
        );
        return ResponseEntity.badRequest().body(error);
    }
}