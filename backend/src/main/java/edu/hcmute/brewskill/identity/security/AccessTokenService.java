package edu.hcmute.brewskill.identity.security;

import edu.hcmute.brewskill.identity.config.AuthenticationProperties;
import edu.hcmute.brewskill.identity.dto.CurrentIdentity;
import edu.hcmute.brewskill.identity.dto.LoginResult;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;

@Component
public class AccessTokenService {
    private final JwtEncoder encoder;
    private final AuthenticationProperties properties;
    private final Clock clock;
    private final RefreshSessions sessions;

    public AccessTokenService(
            JwtEncoder encoder,
            AuthenticationProperties properties,
            Clock clock,
            RefreshSessions sessions) {
        this.encoder = encoder;
        this.properties = properties;
        this.clock = clock;
        this.sessions = sessions;
    }

    public LoginResult issue(CurrentIdentity identity, long version) {
        var authentication =
                org.springframework.security.core.context.SecurityContextHolder.getContext()
                        .getAuthentication();
        if (authentication != null
                && authentication.getPrincipal() instanceof CurrentIdentity current
                && current.sessionId() != null) {
            sessions.advance(current, version);
            return issueForSession(identity, version, current.sessionId(), null);
        }
        return issue(identity, version, false, "PASSWORD");
    }

    public LoginResult issue(
            CurrentIdentity identity, long version, boolean remember, String method) {
        var ticket = sessions.create(identity.userId(), version, remember, method);
        return issueForSession(identity, version, ticket.id(), ticket);
    }

    public LoginResult issueForSession(
            CurrentIdentity identity, long version, UUID session, RefreshSessions.Ticket ticket) {
        Instant now = clock.instant();
        JwtClaimsSet claims =
                JwtClaimsSet.builder()
                        .issuer(properties.issuer())
                        .audience(java.util.List.of(properties.audience()))
                        .subject(identity.userId().toString())
                        .issuedAt(now)
                        .expiresAt(now.plus(properties.accessTtl()))
                        .id(UUID.randomUUID().toString())
                        .claim("token_use", "access")
                        .claim("ver", version)
                        .claim("sid", session.toString())
                        .claim(
                                "roles",
                                identity.activeRoles().stream().map(Enum::name).sorted().toList())
                        .build();
        String token =
                encoder.encode(
                                JwtEncoderParameters.from(
                                        JwsHeader.with(SignatureAlgorithm.RS256)
                                                .type("JWT")
                                                .build(),
                                        claims))
                        .getTokenValue();
        return new LoginResult(
                token,
                "Bearer",
                properties.accessTtl().toSeconds(),
                identity,
                null,
                edu.hcmute.brewskill.identity.domain.OnboardingStatus.COMPLETED,
                null,
                ticket);
    }
}
