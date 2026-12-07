package edu.hcmute.brewskill.identity.service.impl;

import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.PasswordPolicy;
import edu.hcmute.brewskill.identity.dto.RegistrationRequest;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.security.RegistrationRateLimiter;
import edu.hcmute.brewskill.identity.service.*;
import java.sql.SQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class RegistrationServiceImpl implements RegistrationService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final RegistrationRateLimiter limits;
    private final TransactionTemplate transactions;

    public RegistrationServiceImpl(
            UserRepository users,
            PasswordEncoder passwords,
            RegistrationRateLimiter limits,
            PlatformTransactionManager manager) {
        this.users = users;
        this.passwords = passwords;
        this.limits = limits;
        transactions = new TransactionTemplate(manager);
    }

    @Override
    public void register(RegistrationRequest request, String peer) {
        limits.registration(peer);
        if (!PasswordPolicy.isRegistrationPassword(request.password()))
            throw new AuthenticationFailure(
                    400,
                    "PASSWORD_POLICY",
                    "Use at least 8 characters, no whitespace, and at most 72 UTF-8 bytes.");
        if (users.existsByUsernameOrEmail(request.username(), request.email())) throw duplicate();
        String hash = passwords.encode(request.password());
        try {
            transactions.executeWithoutResult(
                    status -> {
                        users.lockUsername(request.username());
                        users.saveAndFlush(
                                User.publicRegistration(
                                        request.username(),
                                        request.email(),
                                        request.fullName(),
                                        hash));
                    });
        } catch (DataIntegrityViolationException error) {
            for (Throwable cause = error; cause != null; cause = cause.getCause())
                if (cause instanceof SQLException sql && "23505".equals(sql.getSQLState()))
                    throw duplicate();
            throw error;
        }
    }

    private AuthenticationFailure duplicate() {
        return new AuthenticationFailure(
                409,
                "IDENTITY_UNAVAILABLE",
                "The username or email is already in use. Try signing in.");
    }
}
