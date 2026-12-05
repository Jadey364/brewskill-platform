package edu.hcmute.brewskill.identity.service.impl;

import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.dto.LoginResult;
import edu.hcmute.brewskill.identity.mapper.IdentityMapper;
import edu.hcmute.brewskill.identity.security.*;
import edu.hcmute.brewskill.identity.service.SessionService;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class SessionServiceImpl implements SessionService {
    private final JdbcTemplate jdbc;
    private final UserRepository users;
    private final RefreshSessions sessions;
    private final AccessTokenService tokens;
    private final Clock clock;
    private final TransactionTemplate transactions;

    public SessionServiceImpl(
            JdbcTemplate jdbc,
            UserRepository users,
            RefreshSessions sessions,
            AccessTokenService tokens,
            Clock clock,
            PlatformTransactionManager manager) {
        this.jdbc = jdbc;
        this.users = users;
        this.sessions = sessions;
        this.tokens = tokens;
        this.clock = clock;
        transactions = new TransactionTemplate(manager);
    }

    @Override
    public LoginResult refresh(String raw) {
        String hash = hash(raw);
        if (hash == null) throw RefreshSessions.invalid();
        LoginResult result =
                transactions.execute(
                        state -> {
                            var found =
                                    jdbc.queryForList(
                                            "SELECT s.user_id,s.id FROM identity_refresh_tokens t JOIN identity_refresh_sessions s ON s.id=t.session_id WHERE t.token_hash=?",
                                            hash);
                            if (found.size() != 1) return null;
                            Long userId = ((Number) found.get(0).get("user_id")).longValue();
                            UUID id = (UUID) found.get(0).get("id");
                            users.lockIdentity(userId).orElseThrow(RefreshSessions::invalid);
                            var family =
                                    jdbc.queryForMap(
                                            "SELECT * FROM identity_refresh_sessions WHERE id=? FOR UPDATE",
                                            id);
                            var token =
                                    jdbc.queryForMap(
                                            "SELECT consumed_at FROM identity_refresh_tokens WHERE token_hash=?",
                                            hash);
                            var user = users.findById(userId).orElseThrow(RefreshSessions::invalid);
                            Instant expiry = ((Timestamp) family.get("expires_at")).toInstant();
                            boolean invalid =
                                    token.get("consumed_at") != null
                                            || family.get("revoked_at") != null
                                            || !expiry.isAfter(clock.instant())
                                            || ((Number) family.get("authorization_version"))
                                                            .longValue()
                                                    != user.getAuthorizationVersion()
                                            || user.getStatus() != AccountStatus.ACTIVE
                                            || user.getOnboardingStatus()
                                                    != OnboardingStatus.COMPLETED;
                            try {
                                RolePolicy.requireActive(
                                        user.getRoles(), user.getDefaultActiveRoles());
                            } catch (IllegalArgumentException error) {
                                invalid = true;
                            }
                            if (invalid) {
                                jdbc.update(
                                        "UPDATE identity_refresh_sessions SET revoked_at=coalesce(revoked_at,?) WHERE id=?",
                                        Timestamp.from(clock.instant()),
                                        id);
                                return null;
                            }
                            jdbc.update(
                                    "UPDATE identity_refresh_tokens SET consumed_at=? WHERE token_hash=?",
                                    Timestamp.from(clock.instant()),
                                    hash);
                            var ticket =
                                    sessions.rotate(
                                            id, (Boolean) family.get("remember_me"), expiry);
                            return tokens.issueForSession(
                                    IdentityMapper.current(user, user.getDefaultActiveRoles()),
                                    user.getAuthorizationVersion(),
                                    id,
                                    ticket);
                        });
        // Throw only after the revocation transaction has committed.
        if (result == null) throw RefreshSessions.invalid();
        return result;
    }

    @Override
    public void logout(String raw) {
        String hash = hash(raw);
        if (hash == null) return;
        transactions.executeWithoutResult(
                state ->
                        jdbc.update(
                                "UPDATE identity_refresh_sessions SET revoked_at=coalesce(revoked_at,?) WHERE id=(SELECT session_id FROM identity_refresh_tokens WHERE token_hash=?)",
                                Timestamp.from(clock.instant()),
                                hash));
    }

    private String hash(String raw) {
        return raw != null && raw.matches("[A-Za-z0-9_-]{43}") ? OpaqueTokens.hash(raw) : null;
    }
}
