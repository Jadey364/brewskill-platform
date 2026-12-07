package edu.hcmute.brewskill.identity.security;

import edu.hcmute.brewskill.identity.config.AuthenticationProperties;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.domain.RolePolicy;
import java.time.Clock;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.Jwt;

final class AccessClaimsValidator implements OAuth2TokenValidator<Jwt> {
    private final AuthenticationProperties properties;
    private final Clock clock;

    AccessClaimsValidator(AuthenticationProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        try {
            if (!"access".equals(jwt.getClaimAsString("token_use"))
                    || !jwt.getAudience().contains(properties.audience())
                    || jwt.getId() == null
                    || jwt.getId().isBlank()
                    || jwt.getClaimAsString("sid") == null
                    || jwt.getSubject() == null
                    || !jwt.getSubject().matches("[1-9][0-9]*")
                    || Long.parseLong(jwt.getSubject()) <= 0
                    || jwt.getIssuedAt() == null
                    || jwt.getExpiresAt() == null
                    || !jwt.getExpiresAt().isAfter(jwt.getIssuedAt())
                    || jwt.getIssuedAt().isAfter(clock.instant())
                    || Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())
                                    .compareTo(properties.accessTtl())
                            > 0
                    || !(jwt.getClaim("ver") instanceof Number version)
                    || version.longValue() < 0
                    || !(version instanceof Long || version instanceof Integer)) {
                return invalid();
            }
            Object rawRoles = jwt.getClaim("roles");
            java.util.UUID.fromString(jwt.getClaimAsString("sid"));
            if (!(rawRoles instanceof List<?> list)
                    || list.size() != 1
                    || list.stream().anyMatch(role -> !(role instanceof String))) {
                return invalid();
            }
            Set<Role> roles = new HashSet<>();
            for (Object role : list) {
                roles.add(Role.valueOf((String) role));
            }
            if (roles.size() != list.size()) return invalid();
            RolePolicy.requireCompatible(roles);
            return OAuth2TokenValidatorResult.success();
        } catch (RuntimeException exception) {
            return invalid();
        }
    }

    private OAuth2TokenValidatorResult invalid() {
        return OAuth2TokenValidatorResult.failure(
                new OAuth2Error("invalid_token", "The access token claims are invalid.", null));
    }
}
