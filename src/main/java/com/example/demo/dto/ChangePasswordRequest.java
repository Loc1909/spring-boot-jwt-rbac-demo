package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;

public record ChangePasswordRequest(
        @NotNull(message = "Old password must not be blank")
        String oldPassword,

        @NotNull(message = "New password must not be blank")
        String newPassword,

        @NotNull(message = "Confirm new password must not be blank")
        String confirmNewPassword
) {
}

