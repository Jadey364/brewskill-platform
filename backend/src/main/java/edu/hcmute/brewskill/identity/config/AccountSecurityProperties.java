package edu.hcmute.brewskill.identity.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("brewskill.account-security")
public record AccountSecurityProperties(
        Duration sessionTtl,
        Duration rememberedTtl,
        Duration otpTtl,
        Duration resendCooldown,
        Duration resetTtl,
        int otpAttempts,
        int loginPeerLimit,
        int loginIdentifierLimit,
        int emailPeerLimit,
        int emailRecipientLimit,
        int verifyPeerLimit,
        boolean emailEnabled,
        String otpKey,
        String mailFrom) {
    public AccountSecurityProperties {
        for (Duration value :
                new Duration[] {sessionTtl, rememberedTtl, otpTtl, resendCooldown, resetTtl})
            if (value == null || value.isNegative() || value.isZero())
                throw new IllegalArgumentException("Account security lifetimes must be positive.");
        if (sessionTtl.compareTo(Duration.ofDays(1)) > 0
                || rememberedTtl.compareTo(Duration.ofDays(30)) > 0
                || otpTtl.compareTo(Duration.ofMinutes(10)) > 0
                || resetTtl.compareTo(Duration.ofMinutes(10)) > 0
                || otpAttempts < 1
                || otpAttempts > 10)
            throw new IllegalArgumentException("Account security settings exceed allowed limits.");
        for (int limit :
                new int[] {
                    loginPeerLimit,
                    loginIdentifierLimit,
                    emailPeerLimit,
                    emailRecipientLimit,
                    verifyPeerLimit
                })
            if (limit < 1 || limit > 10000)
                throw new IllegalArgumentException("Invalid request budget.");
        if (emailEnabled) {
            try {
                if (java.util.Base64.getDecoder().decode(otpKey).length < 32)
                    throw new IllegalArgumentException();
            } catch (RuntimeException error) {
                throw new IllegalArgumentException(
                        "Email delivery requires an external OTP key of at least 32 random bytes.");
            }
            if (mailFrom == null || !mailFrom.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
                throw new IllegalArgumentException(
                        "Email delivery requires a valid sender address.");
        }
    }

    @Override
    public String toString() {
        return "AccountSecurityProperties[redacted]";
    }
}
