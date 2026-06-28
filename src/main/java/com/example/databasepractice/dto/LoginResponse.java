package com.example.databasepractice.dto;

import com.example.databasepractice.domain.Role;

public record LoginResponse(
        Long id,
        String username,
        String displayName,
        Role role
) {
}
