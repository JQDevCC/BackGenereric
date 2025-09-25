package com.coffeeandcode.app.features.users.web;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.List;

public class UserDtos {
    public record UserResponse(Long id, String username, String email, Boolean enabled,
                               List<String> roles, Instant createdAt) {}

    public record CreateUserRequest(
            @NotBlank String username,
            @NotBlank String password,
            String email,
            List<String> roles // ej: ["ROLE_ADMIN","ROLE_USER"]
    ) {}

    public record UpdateUserRequest(
            String email,
            Boolean enabled,
            List<String> roles,
            String password // opcional, si viene se reasigna
    ) {}
}