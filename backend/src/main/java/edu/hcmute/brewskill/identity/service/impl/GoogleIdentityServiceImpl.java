package edu.hcmute.brewskill.identity.service.impl;

import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.AccountStatus;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.security.IdentityContexts;
import edu.hcmute.brewskill.identity.service.*;
import java.time.Duration;
import java.util.Locale;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GoogleIdentityServiceImpl implements GoogleIdentityService {
    private final UserRepository users;
    private final IdentityContexts contexts;
    private final JdbcTemplate jdbc;
    private final java.time.Clock clock;
    private final GoogleUsernameAllocator usernames;

    public GoogleIdentityServiceImpl(
            UserRepository users,
            IdentityContexts contexts,
            JdbcTemplate jdbc,
            java.time.Clock clock,
            GoogleUsernameAllocator usernames) {
        this.users = users;
        this.contexts = contexts;
        this.jdbc = jdbc;
        this.clock = clock;
        this.usernames = usernames;
    }

    @Override
    @Transactional
    public String handoff(OidcUser identity) {
        return authenticate(identity, false, false);
    }

    @Override
    @Transactional
    public String reauthenticate(OidcUser identity) {
        return authenticate(identity, true, false);
    }

    @Override
    @Transactional
    public String handoff(OidcUser identity, boolean remember) {
        return authenticate(identity, false, remember);
    }

    private String authenticate(OidcUser identity, boolean reauthentication, boolean remember) {
        if (identity == null
                || identity.getIdToken() == null
                || identity.getIdToken().getIssuer() == null
                || !"https://accounts.google.com"
                        .equals(identity.getIdToken().getIssuer().toString())) throw invalid();
        String sub = identity.getSubject();
        String email = identity.getEmail();
        if (sub == null
                || sub.isBlank()
                || sub.length() > 255
                || !Boolean.TRUE.equals(identity.getEmailVerified())
                || email == null
                || email.length() > 254
                || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw invalid();
        email = email.strip().toLowerCase(Locale.ROOT);
        if (reauthentication) {
            java.time.Instant authenticated = identity.getIdToken().getClaimAsInstant("auth_time");
            if (authenticated == null
                    || authenticated.isAfter(clock.instant())
                    || authenticated.isBefore(clock.instant().minusSeconds(300))) throw invalid();
        }
        // Serialize lookup/create, including different Google subjects claiming one email.
        jdbc.queryForObject("select 1 from pg_advisory_xact_lock(72431002)", Integer.class);
        Long id = users.findIdByGoogleSubject(sub).orElse(null);
        User user;
        if (id == null) {
            if (reauthentication) throw invalid();
            if (users.findIdByEmail(email).isPresent())
                throw new AuthenticationFailure(
                        409,
                        "GOOGLE_EMAIL_CONFLICT",
                        "An account already uses this email. Sign in with its existing method. Automatic Google linking is unavailable.");
            String name = identity.getFullName();
            if (name == null || name.isBlank()) name = "Google user";
            user =
                    users.saveAndFlush(
                            User.googleRegistration(
                                    sub,
                                    email,
                                    name.substring(0, Math.min(200, name.length())),
                                    usernames.allocate()));
            user.verifyEmail(email, clock.instant());
        } else {
            users.lockIdentity(id).orElseThrow(this::invalid);
            user = users.findById(id).orElseThrow(this::invalid);
        }
        if (user.getStatus() != AccountStatus.ACTIVE)
            throw new AuthenticationFailure(
                    403,
                    "ACCOUNT_UNAVAILABLE",
                    "Your account is locked or inactive. Please contact the administrator.");
        if (reauthentication) {
            if (user.getOnboardingStatus()
                    != edu.hcmute.brewskill.identity.domain.OnboardingStatus.COMPLETED)
                throw invalid();
            return contexts.issue(user, "GOOGLE_REAUTH", Duration.ofMinutes(5));
        }
        user.updateGooglePicture(trustedPicture(identity.getPicture()));
        users.saveAndFlush(user);
        return contexts.issue(user, "GOOGLE_HANDOFF", Duration.ofSeconds(60), remember);
    }

    private String trustedPicture(String picture) {
        if (picture == null || picture.length() > 1024) return null;
        try {
            java.net.URI uri = java.net.URI.create(picture);
            String host = uri.getHost();
            return "https".equals(uri.getScheme())
                            && uri.getUserInfo() == null
                            && uri.getPort() == -1
                            && host != null
                            && (host.equals("googleusercontent.com")
                                    || host.endsWith(".googleusercontent.com"))
                    ? uri.toString()
                    : null;
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private AuthenticationFailure invalid() {
        return new AuthenticationFailure(
                401,
                "GOOGLE_IDENTITY_INVALID",
                "Google did not provide a valid verified identity.");
    }
}
