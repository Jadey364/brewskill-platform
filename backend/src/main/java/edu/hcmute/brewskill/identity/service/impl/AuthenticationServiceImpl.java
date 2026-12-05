package edu.hcmute.brewskill.identity.service.impl;

import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.service.AuthenticationFailure;
import edu.hcmute.brewskill.identity.service.AuthenticationService;
import java.util.Locale;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final edu.hcmute.brewskill.identity.service.AuthenticationCompletion completion;
    private final String dummyHash;

    public AuthenticationServiceImpl(
            UserRepository users,
            PasswordEncoder passwords,
            edu.hcmute.brewskill.identity.service.AuthenticationCompletion completion) {
        this.users = users;
        this.passwords = passwords;
        this.completion = completion;
        dummyHash = passwords.encode(UUID.randomUUID().toString());
    }

    @Override
    public LoginResult login(LoginRequest request) {
        if (!PasswordPolicy.isSupported(request.password())) {
            throw new AuthenticationFailure(400, "VALIDATION_ERROR", "The request is invalid.");
        }
        User user =
                users.findByIdentifier(request.identifier().strip().toLowerCase(Locale.ROOT))
                        .orElse(null);
        String hash =
                user == null || user.getPasswordHash() == null ? dummyHash : user.getPasswordHash();
        boolean matches = passwords.matches(request.password(), hash);
        if (user == null
                || user.getPasswordHash() == null
                || !matches
                || (request.identifier().contains("@") && !user.canSignInWithEmail())) {
            throw new AuthenticationFailure(
                    401,
                    "INVALID_CREDENTIALS",
                    "Login failed. Please check your username or password and try again.");
        }
        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new AuthenticationFailure(
                    403,
                    "ACCOUNT_UNAVAILABLE",
                    "Your account is locked or inactive. Please contact the administrator.");
        }
        return completion.complete(
                user.getId(), user.getAuthorizationVersion(), request.rememberMe());
    }
}
