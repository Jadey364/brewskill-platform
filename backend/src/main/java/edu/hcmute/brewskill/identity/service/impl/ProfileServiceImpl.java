package edu.hcmute.brewskill.identity.service.impl;

import edu.hcmute.brewskill.identity.avatar.LocalAvatarStorage;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.mapper.IdentityMapper;
import edu.hcmute.brewskill.identity.security.AccessTokenService;
import edu.hcmute.brewskill.identity.service.*;
import java.util.Objects;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.*;
import org.springframework.transaction.support.*;

@Service
public class ProfileServiceImpl implements ProfileService {
    private final UserRepository users;
    private final CurrentIdentityFacade identities;
    private final AccessTokenService tokens;
    private final PasswordEncoder passwords;
    private final LocalAvatarStorage avatars;
    private final TransactionTemplate transactions;

    public ProfileServiceImpl(
            UserRepository users,
            CurrentIdentityFacade identities,
            AccessTokenService tokens,
            PasswordEncoder passwords,
            LocalAvatarStorage avatars,
            PlatformTransactionManager manager) {
        this.users = users;
        this.identities = identities;
        this.tokens = tokens;
        this.passwords = passwords;
        this.avatars = avatars;
        transactions = new TransactionTemplate(manager);
    }

    private User owner() {
        CurrentIdentity identity = identities.requireCurrentIdentity();
        users.lockIdentity(identity.userId()).orElseThrow(this::stale);
        User user = users.findById(identity.userId()).orElseThrow(this::stale);
        if (user.getAuthorizationVersion() != identity.authenticatedVersion()
                || user.getStatus() != AccountStatus.ACTIVE
                || user.getOnboardingStatus() != OnboardingStatus.COMPLETED) throw stale();
        RolePolicy.requireActive(user.getRoles(), user.getDefaultActiveRoles());
        return user;
    }

    @Override
    public LoginResult update(ProfileUpdate input) {
        try {
            return transactions.execute(
                    state -> {
                        User user = owner();
                        if (input.email() != null
                                && users.findIdByEmail(input.email())
                                        .filter(id -> !id.equals(user.getId()))
                                        .isPresent()) throw duplicate();
                        if (input.email() != null
                                && !Objects.equals(input.email(), user.getEmail()))
                            throw new AuthenticationFailure(
                                    409,
                                    "EMAIL_VERIFICATION_REQUIRED",
                                    "Verify your email in Account Security before changing it.");
                        user.updateProfile(input.fullName(), user.getEmail());
                        users.saveAndFlush(user);
                        return session(user);
                    });
        } catch (DataIntegrityViolationException error) {
            throw duplicate();
        }
    }

    @Override
    public void changePassword(PasswordChange input) {
        transactions.executeWithoutResult(
                state -> {
                    User user = owner();
                    if (!user.hasLocalPassword())
                        throw new AuthenticationFailure(
                                409,
                                "GOOGLE_MANAGED_CREDENTIAL",
                                "Google manages this account's password.");
                    if (!PasswordPolicy.isSupported(input.currentPassword())
                            || !passwords.matches(input.currentPassword(), user.getPasswordHash()))
                        throw new AuthenticationFailure(
                                400,
                                "CURRENT_PASSWORD_INVALID",
                                "The current password is incorrect.");
                    if (!PasswordPolicy.isRegistrationPassword(input.newPassword()))
                        throw new AuthenticationFailure(
                                400,
                                "PASSWORD_POLICY",
                                "Use at least 8 characters, no whitespace, and at most 72 UTF-8 bytes.");
                    user.changePassword(passwords.encode(input.newPassword()));
                    users.saveAndFlush(user);
                });
    }

    @Override
    public LoginResult uploadAvatar(byte[] input, String type) {
        return transactions.execute(
                state -> {
                    User user = owner();
                    String previous = user.getAvatarKey();
                    String key = avatars.store(input, type);
                    cleanup(key, previous);
                    user.setAvatarKey(key);
                    users.saveAndFlush(user);
                    return session(user);
                });
    }

    @Override
    public LoginResult removeAvatar() {
        return transactions.execute(
                state -> {
                    User user = owner();
                    String previous = user.getAvatarKey();
                    user.setAvatarKey(null);
                    users.saveAndFlush(user);
                    cleanup(null, previous);
                    return session(user);
                });
    }

    @Override
    public byte[] avatar() {
        return Objects.requireNonNull(
                transactions.execute(
                        state -> {
                            User user = owner();
                            return avatars.read(user.getAvatarKey());
                        }));
    }

    private void cleanup(String created, String previous) {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status == STATUS_COMMITTED) avatars.remove(previous);
                        else avatars.remove(created);
                    }
                });
    }

    private LoginResult session(User user) {
        return tokens.issue(
                IdentityMapper.current(user, user.getDefaultActiveRoles()),
                user.getAuthorizationVersion());
    }

    private AuthenticationFailure stale() {
        return new AuthenticationFailure(
                401, "UNAUTHORIZED", "Your account has changed. Please sign in again.");
    }

    private AuthenticationFailure duplicate() {
        return new AuthenticationFailure(
                409, "EMAIL_UNAVAILABLE", "The email address is already in use.");
    }
}
