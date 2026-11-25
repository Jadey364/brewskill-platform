package edu.hcmute.brewskill.identity.dto;

import jakarta.validation.constraints.*;
import java.util.Locale;

public record ProfileUpdate(
        @NotBlank @Size(max = 200) String fullName, @Email @Size(max = 254) String email) {
    public ProfileUpdate {
        fullName = fullName == null ? null : fullName.strip();
        email = email == null || email.isBlank() ? null : email.strip().toLowerCase(Locale.ROOT);
    }
}
