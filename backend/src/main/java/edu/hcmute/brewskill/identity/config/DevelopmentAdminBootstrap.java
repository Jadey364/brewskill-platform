package edu.hcmute.brewskill.identity.config;

import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.entity.User;
import jakarta.validation.Validation;
import jakarta.validation.constraints.*;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DevelopmentAdminBootstrap implements ApplicationRunner {
    private final AuthenticationProperties properties;
    private final Environment environment;
    private final UserRepository users;
    private final PasswordEncoder passwords;

    public DevelopmentAdminBootstrap(
            AuthenticationProperties properties,
            Environment environment,
            UserRepository users,
            PasswordEncoder passwords) {
        this.properties = properties;
        this.environment = environment;
        this.users = users;
        this.passwords = passwords;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        AuthenticationProperties.Bootstrap config = properties.bootstrap();
        if (config == null || !config.enabled()) {
            return;
        }
        if (!Arrays.equals(environment.getActiveProfiles(), new String[] {"dev"})) {
            throw new IllegalStateException(
                    "ADMIN bootstrap requires the dev profile exclusively.");
        }
        BootstrapIdentity identity =
                new BootstrapIdentity(config.username(), config.email(), config.fullName());
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            if (!factory.getValidator().validate(identity).isEmpty()
                    || !PasswordPolicy.isSupported(config.password())) {
                throw new IllegalStateException(
                        "Valid ADMIN identity and a supported password are required.");
            }
        }
        String username = config.username().toLowerCase(Locale.ROOT);
        String email =
                config.email() == null || config.email().isBlank()
                        ? null
                        : config.email().strip().toLowerCase(Locale.ROOT);
        users.acquireBootstrapLock();
        User existing = users.findByUsername(username).orElse(null);
        if (existing != null) {
            if (!username.equals(existing.getUsername())
                    || existing.getStatus() != AccountStatus.ACTIVE
                    || !existing.getRoles().equals(Set.of(Role.ADMIN))) {
                throw new IllegalStateException(
                        "ADMIN bootstrap conflicts with an existing account; no account was changed.");
            }
            return;
        }
        if (email != null && users.findIdByEmail(email).isPresent()) {
            throw new IllegalStateException(
                    "ADMIN bootstrap identity conflicts with an existing account; no account was changed.");
        }
        if (!PasswordPolicy.isRegistrationPassword(config.password())) {
            throw new IllegalStateException(
                    "New ADMIN passwords require at least 8 characters, no whitespace and at most 72 UTF-8 bytes.");
        }
        users.saveAndFlush(
                User.passwordUser(
                        username,
                        email,
                        config.fullName(),
                        passwords.encode(config.password()),
                        Set.of(Role.ADMIN)));
    }

    private record BootstrapIdentity(
            @NotBlank @Pattern(regexp = "[A-Za-z0-9._-]{3,100}") String username,
            @Email @Size(max = 254) String email,
            @NotBlank @Size(max = 200) String fullName) {}
}
