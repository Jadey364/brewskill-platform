package edu.hcmute.brewskill.identity.service.impl;

import edu.hcmute.brewskill.identity.config.AccountSecurityProperties;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.dto.AccountSecurityRequests.*;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.mail.IdentityEmailSender;
import edu.hcmute.brewskill.identity.mapper.IdentityMapper;
import edu.hcmute.brewskill.identity.security.*;
import edu.hcmute.brewskill.identity.service.*;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class AccountSecurityServiceImpl implements AccountSecurityService {
    private final UserRepository users;
    private final CurrentIdentityFacade identities;
    private final IdentityOtp otp;
    private final IdentityContexts contexts;
    private final RegistrationRateLimiter limits;
    private final PasswordEncoder passwords;
    private final AccessTokenService tokens;
    private final RefreshSessions sessions;
    private final IdentityEmailSender mail;
    private final TaskExecutor delivery;
    private final AccountSecurityProperties properties;
    private final JdbcTemplate jdbc;
    private final Clock clock;
    private final TransactionTemplate transactions;
    private static final org.slf4j.Logger LOG =
            org.slf4j.LoggerFactory.getLogger(AccountSecurityServiceImpl.class);

    public AccountSecurityServiceImpl(
            UserRepository users,
            CurrentIdentityFacade identities,
            IdentityOtp otp,
            IdentityContexts contexts,
            RegistrationRateLimiter limits,
            PasswordEncoder passwords,
            AccessTokenService tokens,
            RefreshSessions sessions,
            IdentityEmailSender mail,
            @Qualifier("identityMailExecutor") TaskExecutor delivery,
            AccountSecurityProperties properties,
            JdbcTemplate jdbc,
            Clock clock,
            PlatformTransactionManager manager) {
        this.users = users;
        this.identities = identities;
        this.otp = otp;
        this.contexts = contexts;
        this.limits = limits;
        this.passwords = passwords;
        this.tokens = tokens;
        this.sessions = sessions;
        this.mail = mail;
        this.delivery = delivery;
        this.properties = properties;
        this.jdbc = jdbc;
        this.clock = clock;
        transactions = new TransactionTemplate(manager);
    }

    @Override
    public Challenge link(Link input, String googleProof, String peer) {
        requireDelivery();
        limits.email(peer, input.email());
        var issued =
                transactions.execute(
                        state -> {
                            User user = owner();
                            reauthenticate(user, input.currentPassword(), googleProof);
                            available(input.email(), user.getId());
                            return otp.issue(
                                    user.getId(),
                                    user.getAuthorizationVersion(),
                                    "EMAIL_LINK",
                                    input.email());
                        });
        if (issued.raw() != null) {
            try {
                mail.send(issued.email(), issued.raw(), issued.purpose());
            } catch (RuntimeException error) {
                otp.invalidate(issued.response().challengeId());
                throw error;
            }
        }
        return issued.response();
    }

    @Override
    public LoginResult verifyEmail(Verification input, String peer) {
        requireDelivery();
        limits.verification(peer);
        try {
            var result =
                    transactions.execute(
                            state -> {
                                User user = owner();
                                var challenge = otp.find(input.challengeId());
                                if (!otp.consume(
                                        input.challengeId(),
                                        input.otp(),
                                        user.getId(),
                                        user.getAuthorizationVersion(),
                                        "EMAIL_LINK")) return null;
                                String email = (String) challenge.get("email");
                                available(email, user.getId());
                                user.verifyEmail(email, clock.instant());
                                users.saveAndFlush(user);
                                return token(user);
                            });
            if (result == null) throw invalidOtp();
            return result;
        } catch (DataIntegrityViolationException error) {
            throw duplicate();
        }
    }

    @Override
    public LoginResult removeEmail(Reauthenticate input, String googleProof, String peer) {
        limits.verification(peer);
        return transactions.execute(
                state -> {
                    User user = owner();
                    reauthenticate(user, input.currentPassword(), googleProof);
                    if (user.getUsername() == null && !user.hasGoogleIdentity())
                        throw new AuthenticationFailure(
                                409,
                                "EMAIL_REQUIRED_FOR_ACCESS",
                                "Contact an administrator before removing your only sign-in identifier.");
                    user.removeEmail();
                    users.saveAndFlush(user);
                    jdbc.update(
                            "DELETE FROM identity_email_challenges WHERE user_id=?", user.getId());
                    jdbc.update("DELETE FROM identity_reset_grants WHERE user_id=?", user.getId());
                    return token(user);
                });
    }

    @Override
    public Challenge recover(Recovery input, String peer) {
        requireDelivery();
        limits.email(peer, input.email());
        var issued =
                transactions.execute(
                        state -> {
                            Long id = users.findIdByEmail(input.email()).orElse(null);
                            User user = null;
                            if (id != null) {
                                users.lockIdentity(id).orElseThrow(RefreshSessions::invalid);
                                user = users.findById(id).orElseThrow(RefreshSessions::invalid);
                            }
                            boolean eligible = eligible(user, input.email());
                            return otp.issue(
                                    eligible ? user.getId() : null,
                                    eligible ? user.getAuthorizationVersion() : 0,
                                    "PASSWORD_RESET",
                                    input.email());
                        });
        // SMTP timing/failure must not reveal whether a public recovery recipient exists.
        try {
            delivery.execute(
                    () -> {
                        if (issued.userId() == null || issued.raw() == null) return;
                        try {
                            mail.send(issued.email(), issued.raw(), issued.purpose());
                        } catch (RuntimeException error) {
                            otp.invalidate(issued.response().challengeId());
                            LOG.warn(
                                    "Recovery email delivery failed; the challenge was invalidated.");
                        }
                    });
        } catch (RuntimeException error) {
            otp.invalidate(issued.response().challengeId());
            LOG.warn("Recovery delivery capacity exceeded; the challenge was invalidated.");
        }
        return issued.response();
    }

    @Override
    public ResetAuthorization verifyRecovery(Verification input, String peer) {
        requireDelivery();
        limits.verification(peer);
        var result =
                transactions.execute(
                        state -> {
                            var challenge = otp.find(input.challengeId());
                            if (challenge == null || challenge.get("user_id") == null) return null;
                            Long id = ((Number) challenge.get("user_id")).longValue();
                            users.lockIdentity(id).orElseThrow(RefreshSessions::invalid);
                            User user = users.findById(id).orElseThrow(RefreshSessions::invalid);
                            String email = (String) challenge.get("email");
                            if (!eligible(user, email)
                                    || !otp.consume(
                                            input.challengeId(),
                                            input.otp(),
                                            id,
                                            user.getAuthorizationVersion(),
                                            "PASSWORD_RESET")) return null;
                            String raw = OpaqueTokens.generate();
                            jdbc.update("DELETE FROM identity_reset_grants WHERE user_id=?", id);
                            jdbc.update(
                                    "INSERT INTO identity_reset_grants(token_hash,user_id,authorization_version,email,expires_at) VALUES (?,?,?,?,?)",
                                    OpaqueTokens.hash(raw),
                                    id,
                                    user.getAuthorizationVersion(),
                                    email,
                                    Timestamp.from(clock.instant().plus(properties.resetTtl())));
                            return new ResetAuthorization(raw, properties.resetTtl().toSeconds());
                        });
        if (result == null) throw invalidOtp();
        return result;
    }

    @Override
    public void reset(Reset input, String peer) {
        limits.verification(peer);
        if (!input.password().equals(input.confirmPassword())
                || !PasswordPolicy.isRegistrationPassword(input.password()))
            throw new AuthenticationFailure(
                    400,
                    "PASSWORD_POLICY",
                    "Passwords must match. Use at least 8 characters, no whitespace, and at most 72 UTF-8 bytes.");
        boolean changed =
                Boolean.TRUE.equals(
                        transactions.execute(
                                state -> {
                                    String hash = OpaqueTokens.hash(input.authorization());
                                    var found =
                                            jdbc.queryForList(
                                                    "SELECT user_id FROM identity_reset_grants WHERE token_hash=?",
                                                    Long.class,
                                                    hash);
                                    if (found.size() != 1) return false;
                                    Long id = found.get(0);
                                    users.lockIdentity(id).orElseThrow(RefreshSessions::invalid);
                                    var grants =
                                            jdbc.queryForList(
                                                    "SELECT * FROM identity_reset_grants WHERE token_hash=? FOR UPDATE",
                                                    hash);
                                    if (grants.size() != 1) return false;
                                    var grant = grants.get(0);
                                    User user =
                                            users.findById(id)
                                                    .orElseThrow(RefreshSessions::invalid);
                                    if (grant.get("consumed_at") != null
                                            || !((Timestamp) grant.get("expires_at"))
                                                    .toInstant()
                                                    .isAfter(clock.instant())
                                            || ((Number) grant.get("authorization_version"))
                                                            .longValue()
                                                    != user.getAuthorizationVersion()
                                            || !eligible(user, (String) grant.get("email")))
                                        return false;
                                    jdbc.update(
                                            "UPDATE identity_reset_grants SET consumed_at=? WHERE token_hash=?",
                                            Timestamp.from(clock.instant()),
                                            hash);
                                    user.changePassword(passwords.encode(input.password()));
                                    users.saveAndFlush(user);
                                    sessions.revokeAll(id);
                                    jdbc.update(
                                            "DELETE FROM identity_email_challenges WHERE user_id=?",
                                            id);
                                    return true;
                                }));
        if (!changed)
            throw new AuthenticationFailure(
                    400,
                    "RESET_AUTHORIZATION_INVALID",
                    "This reset request is invalid or has expired. Start password recovery again.");
    }

    private User owner() {
        CurrentIdentity current = identities.requireCurrentIdentity();
        users.lockIdentity(current.userId()).orElseThrow(RefreshSessions::invalid);
        User user = users.findById(current.userId()).orElseThrow(RefreshSessions::invalid);
        if (user.getAuthorizationVersion() != current.authenticatedVersion()
                || user.getStatus() != AccountStatus.ACTIVE
                || user.getOnboardingStatus() != OnboardingStatus.COMPLETED)
            throw RefreshSessions.invalid();
        return user;
    }

    private void reauthenticate(User user, String password, String googleProof) {
        if (user.hasLocalPassword()) {
            if (password == null
                    || !PasswordPolicy.isSupported(password)
                    || !passwords.matches(password, user.getPasswordHash()))
                throw new AuthenticationFailure(
                        400, "CURRENT_PASSWORD_INVALID", "The current password is incorrect.");
        } else {
            try {
                if (!user.hasGoogleIdentity()
                        || !Objects.equals(
                                contexts.identify(googleProof, "GOOGLE_REAUTH"), user.getId()))
                    throw IdentityContexts.invalid();
                contexts.validate(googleProof, user, "GOOGLE_REAUTH", false);
            } catch (AuthenticationFailure error) {
                throw new AuthenticationFailure(
                        403,
                        "REAUTHENTICATION_REQUIRED",
                        "Confirm your identity with Google before changing your recovery email.");
            }
        }
    }

    private void available(String email, Long owner) {
        if (users.findIdByEmail(email).filter(id -> !id.equals(owner)).isPresent())
            throw duplicate();
    }

    private boolean eligible(User user, String email) {
        return user != null
                && user.hasLocalPassword()
                && user.getEmailVerifiedAt() != null
                && email.equals(user.getEmail())
                && user.getStatus() == AccountStatus.ACTIVE
                && user.getOnboardingStatus() == OnboardingStatus.COMPLETED;
    }

    private LoginResult token(User user) {
        return tokens.issue(
                IdentityMapper.current(user, user.getDefaultActiveRoles()),
                user.getAuthorizationVersion());
    }

    private void requireDelivery() {
        if (!properties.emailEnabled())
            throw new AuthenticationFailure(
                    503,
                    "EMAIL_DELIVERY_UNAVAILABLE",
                    "Email delivery is unavailable. Please try again later or contact an administrator.");
    }

    private AuthenticationFailure duplicate() {
        return new AuthenticationFailure(
                409, "EMAIL_UNAVAILABLE", "The email address is already in use.");
    }

    private AuthenticationFailure invalidOtp() {
        return new AuthenticationFailure(
                400,
                "OTP_INVALID",
                "The code is incorrect, expired, or already used. Request a new code and try again.");
    }
}
