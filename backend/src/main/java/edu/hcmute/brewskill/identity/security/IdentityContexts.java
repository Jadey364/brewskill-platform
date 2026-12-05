package edu.hcmute.brewskill.identity.security;

import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.service.AuthenticationFailure;
import java.sql.Timestamp;
import java.time.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class IdentityContexts {
    private final JdbcTemplate jdbc;
    private final Clock clock;

    public IdentityContexts(JdbcTemplate jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    /** Caller holds the user row lock in its transaction. */
    public String issue(User user, String purpose, Duration ttl) {
        return issue(user, purpose, ttl, false);
    }

    public String issue(User user, String purpose, Duration ttl, boolean remember) {
        jdbc.update(
                "DELETE FROM identity_contexts WHERE user_id=? AND purpose=?",
                user.getId(),
                purpose);
        String raw = OpaqueTokens.generate();
        jdbc.update(
                "INSERT INTO identity_contexts(token_hash,user_id,authorization_version,purpose,expires_at,remember_me) VALUES (?,?,?,?,?,?)",
                OpaqueTokens.hash(raw),
                user.getId(),
                user.getAuthorizationVersion(),
                purpose,
                Timestamp.from(clock.instant().plus(ttl)),
                remember);
        return raw;
    }

    public boolean remember(String raw) {
        if (raw == null || !raw.matches("[A-Za-z0-9_-]{43}")) throw invalid();
        var found =
                jdbc.queryForList(
                        "SELECT remember_me FROM identity_contexts WHERE token_hash=?",
                        Boolean.class,
                        OpaqueTokens.hash(raw));
        if (found.size() != 1) throw invalid();
        return found.get(0);
    }

    public Long identify(String raw, String purpose) {
        if (raw == null || !raw.matches("[A-Za-z0-9_-]{43}")) throw invalid();
        var ids =
                jdbc.queryForList(
                        "SELECT user_id FROM identity_contexts WHERE token_hash=? AND purpose=? AND expires_at>?",
                        Long.class,
                        OpaqueTokens.hash(raw),
                        purpose,
                        Timestamp.from(clock.instant()));
        if (ids.size() != 1) throw invalid();
        return ids.get(0);
    }

    public void validate(String raw, User user, String purpose, boolean consume) {
        String condition =
                " WHERE token_hash=? AND user_id=? AND authorization_version=? AND purpose=? AND expires_at>?";
        Object[] args = {
            OpaqueTokens.hash(raw),
            user.getId(),
            user.getAuthorizationVersion(),
            purpose,
            Timestamp.from(clock.instant())
        };
        int count =
                consume
                        ? jdbc.update("DELETE FROM identity_contexts" + condition, args)
                        : jdbc.queryForObject(
                                "SELECT count(*) FROM identity_contexts" + condition,
                                Integer.class,
                                args);
        if (count != 1) throw invalid();
    }

    public static AuthenticationFailure invalid() {
        return new AuthenticationFailure(
                401,
                "CONTEXT_EXPIRED",
                "Your sign-in context has expired or changed. Please sign in again.");
    }
}
