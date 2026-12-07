package edu.hcmute.brewskill.identity.security;

import edu.hcmute.brewskill.identity.config.AccountSecurityProperties;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.dto.CurrentIdentity;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.service.AuthenticationFailure;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Persistence operations participate in the caller's identity-first transaction. */
@Component
public class RefreshSessions {
    private final JdbcTemplate jdbc;
    private final Clock clock;
    private final AccountSecurityProperties properties;

    public RefreshSessions(JdbcTemplate jdbc, Clock clock, AccountSecurityProperties properties) {
        this.jdbc = jdbc;
        this.clock = clock;
        this.properties = properties;
    }

    public Ticket create(Long user, long version, boolean remember, String method) {
        UUID id = UUID.randomUUID();
        Instant now = clock.instant();
        jdbc.update(
                "DELETE FROM identity_refresh_sessions WHERE user_id=? AND expires_at<=?",
                user,
                Timestamp.from(now));
        Instant expires = now.plus(remember ? properties.rememberedTtl() : properties.sessionTtl());
        jdbc.update(
                "INSERT INTO identity_refresh_sessions(id,user_id,authorization_version,remember_me,authentication_method,created_at,expires_at) VALUES (?,?,?,?,?,?,?)",
                id,
                user,
                version,
                remember,
                method,
                Timestamp.from(now),
                Timestamp.from(expires));
        return rotate(id, remember, expires);
    }

    public Ticket rotate(UUID id, boolean remember, Instant expires) {
        String raw = OpaqueTokens.generate();
        jdbc.update(
                "INSERT INTO identity_refresh_tokens(token_hash,session_id) VALUES (?,?)",
                OpaqueTokens.hash(raw),
                id);
        return new Ticket(id, raw, remember, expires);
    }

    public void requireValid(UUID id, User user) {
        if (id == null
                || jdbc.queryForObject(
                                "SELECT count(*) FROM identity_refresh_sessions WHERE id=? AND user_id=? AND authorization_version=? AND revoked_at IS NULL AND expires_at>?",
                                Integer.class,
                                id,
                                user.getId(),
                                user.getAuthorizationVersion(),
                                Timestamp.from(clock.instant()))
                        != 1) throw invalid();
    }

    public void advance(CurrentIdentity current, long version) {
        int changed =
                jdbc.update(
                        "UPDATE identity_refresh_sessions SET authorization_version=? WHERE id=? AND user_id=? AND authorization_version=? AND revoked_at IS NULL AND expires_at>?",
                        version,
                        current.sessionId(),
                        current.userId(),
                        current.authenticatedVersion(),
                        Timestamp.from(clock.instant()));
        if (changed != 1) throw invalid();
    }

    public void revokeAll(Long user) {
        jdbc.update(
                "UPDATE identity_refresh_sessions SET revoked_at=? WHERE user_id=? AND revoked_at IS NULL",
                Timestamp.from(clock.instant()),
                user);
    }

    public static AuthenticationFailure invalid() {
        return new AuthenticationFailure(
                401, "SESSION_EXPIRED", "Your session has expired. Please sign in again.");
    }

    public record Ticket(UUID id, String raw, boolean remember, Instant expiresAt) {
        @Override
        public String toString() {
            return "SessionTicket[redacted]";
        }
    }
}
