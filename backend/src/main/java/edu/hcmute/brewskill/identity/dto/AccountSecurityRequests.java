package edu.hcmute.brewskill.identity.dto;

import jakarta.validation.constraints.*;
import java.util.Locale;
import java.util.UUID;

public final class AccountSecurityRequests {
    private AccountSecurityRequests() {}

    public static String normalize(String email) {
        return email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }

    public record Link(
            @NotBlank @Email @Size(max = 254) String email,
            @Size(max = 72) String currentPassword) {
        public Link {
            email = normalize(email);
        }

        @Override
        public String toString() {
            return "EmailLink[redacted]";
        }
    }

    public record Reauthenticate(@Size(max = 72) String currentPassword) {
        @Override
        public String toString() {
            return "Reauthentication[redacted]";
        }
    }

    public record Recovery(@NotBlank @Email @Size(max = 254) String email) {
        public Recovery {
            email = normalize(email);
        }

        @Override
        public String toString() {
            return "RecoveryRequest[redacted]";
        }
    }

    public record Verification(
            @NotNull UUID challengeId, @NotBlank @Pattern(regexp = "[0-9]{6}") String otp) {
        @Override
        public String toString() {
            return "OtpVerification[redacted]";
        }
    }

    public record Reset(
            @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{43}") String authorization,
            @NotBlank @Size(max = 72) String password,
            @NotBlank @Size(max = 72) String confirmPassword) {
        @Override
        public String toString() {
            return "PasswordReset[redacted]";
        }
    }

    public record Challenge(UUID challengeId, long resendAfterSeconds, String message) {}

    public record ResetAuthorization(String authorization, long expiresIn) {
        @Override
        public String toString() {
            return "ResetAuthorization[redacted]";
        }
    }
}
