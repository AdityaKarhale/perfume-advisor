package com.perfumeadvisor.auth.dto;

import com.perfumeadvisor.user.User;

import java.time.Instant;
import java.util.UUID;

/**
 * Public user representation returned by auth endpoints. Never exposes {@code passwordHash}.
 */
public record UserResponse(
        UUID id,
        String email,
        Instant createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getCreatedAt());
    }
}
