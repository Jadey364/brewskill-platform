package edu.hcmute.brewskill.identity.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("brewskill.auth")
public record AuthenticationProperties(
        String issuer,
        String audience,
        Duration accessTtl,
        String privateKey,
        String publicKey,
        boolean cookieSecure,
        Bootstrap bootstrap) {
    public record Bootstrap(
            boolean enabled, String username, String email, String fullName, String password) {
        @Override
        public String toString() {
            return "Bootstrap[redacted]";
        }
    }
}
