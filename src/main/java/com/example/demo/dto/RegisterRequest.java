package com.example.demo.dto;

import com.example.demo.entity.Role;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotNull(message = "Username must not be blank")
        @Size(min = 3, max = 50, message = "Username must be 3–50 characters long")
        String username,

        @NotNull(message = "Password must not be blank")
        @Size(min = 6, message = "Password must be at least 6 characters")
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$",
                message = "Password must contain at least one uppercase letter, one digit, and one special character"
        )
        String password,

        @NotNull(message = "Role must not be null")
        Role role) {}