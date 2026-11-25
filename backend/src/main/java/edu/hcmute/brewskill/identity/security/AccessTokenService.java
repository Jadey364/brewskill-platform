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

    public AccessTokenService(
            JwtEncoder encoder, AuthenticationProperties properties, Clock clock) {
        this.encoder = encoder;
        this.properties = properties;
        this.clock = clock;
    }

    public LoginResult issue(CurrentIdentity identity, long version) {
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
        return new LoginResult(token, "Bearer", properties.accessTtl().toSeconds(), identity);
    }
}
