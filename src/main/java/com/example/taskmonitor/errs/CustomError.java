package com.example.taskmonitor.errs;

public class CustomError extends RuntimeException {
    private final Integer statusCode;

    public CustomError(String message, Integer statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public Integer getStatusCode() {
        return statusCode;
    }
}
