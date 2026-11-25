package edu.hcmute.brewskill.identity.dto;

import jakarta.validation.constraints.*;
import java.util.Locale;

public record RegistrationRequest(
        @NotBlank @Size(max = 200) String fullName,
        @NotBlank @Pattern(regexp = "[a-z0-9._-]{3,100}") String username,
        @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 72) String password) {
    public RegistrationRequest {
        fullName = fullName == null ? null : fullName.strip();
        username = username == null ? null : username.strip().toLowerCase(Locale.ROOT);
        email = email == null || email.isBlank() ? null : email.strip().toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return "RegistrationRequest[redacted]";
    }
}
