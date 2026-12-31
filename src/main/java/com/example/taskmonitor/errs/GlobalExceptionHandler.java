package com.example.taskmonitor.errs;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Handle my CustomError
    @ExceptionHandler(CustomError.class)
    public ResponseEntity<Map<String, Object>> handleCustomError(CustomError ex) {
        return ResponseEntity
                .status(ex.getStatusCode())
                .body(Map.of(
                        "success", false,
                        "message", ex.getMessage()
                ));
    }

    // (Optional) Handle all other exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericError(Exception ex) {
        return ResponseEntity
                .status(500)
                .body(Map.of(
                        "success", false,
                        "message", "An unexpected error occurred: " + ex.getMessage()
                ));
    }
}
