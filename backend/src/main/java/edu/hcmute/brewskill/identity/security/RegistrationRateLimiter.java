package edu.hcmute.brewskill.identity.security;

import edu.hcmute.brewskill.identity.config.RegistrationProperties;
import edu.hcmute.brewskill.identity.service.RateLimitFailure;
import java.sql.Timestamp;
import java.time.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(propagation = Propagation.REQUIRES_NEW, noRollbackFor = RateLimitFailure.class)
public class RegistrationRateLimiter {
    private final JdbcTemplate jdbc;
    private final RegistrationProperties properties;
    private final Clock clock;
    private final edu.hcmute.brewskill.identity.config.AccountSecurityProperties security;

    public RegistrationRateLimiter(
            JdbcTemplate jdbc,
            RegistrationProperties properties,
            Clock clock,
            edu.hcmute.brewskill.identity.config.AccountSecurityProperties security) {
        this.jdbc = jdbc;
        this.properties = properties;
        this.clock = clock;
        this.security = security;
    }

    public void registration(String peer) {
        consume("register:" + peer, properties.registerLimitPerMinute(), Duration.ofMinutes(1));
    }

    public void login(String peer, String identifier) {
        consume("login-peer:" + peer, security.loginPeerLimit(), Duration.ofMinutes(1));
        consume(
                "login-identifier:" + identifier.strip().toLowerCase(java.util.Locale.ROOT),
                security.loginIdentifierLimit(),
                Duration.ofMinutes(5));
    }

    public void email(String peer, String email) {
        consume("email-peer:" + peer, security.emailPeerLimit(), Duration.ofMinutes(1));
        consume("email-recipient:" + email, security.emailRecipientLimit(), Duration.ofHours(1));
    }

    public void verification(String peer) {
        consume("verify-peer:" + peer, security.verifyPeerLimit(), Duration.ofMinutes(1));
    }

    private void consume(String scope, int limit, Duration window) {
        Instant now = clock.instant();
        jdbc.update("DELETE FROM auth_request_limits WHERE expires_at <= ?", Timestamp.from(now));
        Counter counter =
                jdbc.queryForObject(
                        """
                INSERT INTO auth_request_limits(bucket_key,request_count,expires_at) VALUES (?,1,?)
                ON CONFLICT (bucket_key) DO UPDATE SET
                    request_count = CASE WHEN auth_request_limits.expires_at <= ? THEN 1
                        ELSE LEAST(auth_request_limits.request_count + 1, ?) END,
                    expires_at = CASE WHEN auth_request_limits.expires_at <= ? THEN EXCLUDED.expires_at
                        ELSE auth_request_limits.expires_at END
                RETURNING request_count, expires_at
                """,
                        (row, index) -> new Counter(row.getInt(1), row.getTimestamp(2).toInstant()),
                        OpaqueTokens.hash(scope),
                        Timestamp.from(now.plus(window)),
                        Timestamp.from(now),
                        limit + 1,
                        Timestamp.from(now));
        if (counter == null || counter.count() > limit) {
            throw new RateLimitFailure(
                    counter == null
                            ? window.toSeconds()
                            : Duration.between(now, counter.expiresAt()).toSeconds());
        }
    }

    private record Counter(int count, Instant expiresAt) {}
}
