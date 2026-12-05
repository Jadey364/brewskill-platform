package edu.hcmute.brewskill.identity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank @Size(max = 254) String identifier,
        @NotBlank @Size(max = 72) String password,
        boolean rememberMe) {
    public LoginRequest(String identifier, String password) {
        this(identifier, password, false);
    }

    @Override
    public String toString() {
        return "LoginRequest[redacted]";
    }
}
