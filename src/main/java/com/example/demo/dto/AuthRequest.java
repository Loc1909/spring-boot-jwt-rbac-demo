package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;

public record AuthRequest(
        @NotNull(message = "Username must not be blank")
        String username,

        @NotNull(message = "Password must not be blank")
        String password
) {
}
