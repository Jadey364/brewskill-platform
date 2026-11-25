package edu.hcmute.brewskill.identity.dto;

import jakarta.validation.constraints.*;

public record PasswordChange(
        @NotBlank @Size(max = 72) String currentPassword,
        @NotBlank @Size(max = 72) String newPassword) {
    @Override
    public String toString() {
        return "PasswordChange[redacted]";
    }
}
