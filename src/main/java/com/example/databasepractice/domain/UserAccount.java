package com.example.databasepractice.domain;

import java.time.LocalDateTime;

public record UserAccount(
        Long id,
        String username,
        String passwordHash,
        String displayName,
        Role role,
        UserStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
