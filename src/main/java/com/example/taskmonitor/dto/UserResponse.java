package com.example.taskmonitor.dto;

import com.example.taskmonitor.model.User;
import java.time.Instant;

public record UserResponse(
        String id,
        String fullName,
        String email,
        String role,
        Instant createdAt,
        Instant updatedAt
) {
    // Helper method to convert a User entity into a safe UserResponse
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}