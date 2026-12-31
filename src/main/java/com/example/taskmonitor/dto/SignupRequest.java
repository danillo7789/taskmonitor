package com.example.taskmonitor.dto;

public record SignupRequest(
        String fullName,
        String email,
        String password
) {}