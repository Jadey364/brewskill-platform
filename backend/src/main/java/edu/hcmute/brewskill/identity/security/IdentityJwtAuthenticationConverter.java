package edu.hcmute.brewskill.identity.security;

import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.dto.CurrentIdentity;
import edu.hcmute.brewskill.identity.entity.User;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class IdentityJwtAuthenticationConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {
    private final UserRepository users;
    private final RefreshSessions sessions;

    public IdentityJwtAuthenticationConverter(UserRepository users, RefreshSessions sessions) {
        this.users = users;
        this.sessions = sessions;
    }

    @Override
    @Transactional(readOnly = true)
    public AbstractAuthenticationToken convert(Jwt jwt) {
        try {
            User user = users.findById(Long.parseLong(jwt.getSubject())).orElseThrow(this::invalid);
            Number version = jwt.getClaim("ver");
            java.util.UUID session = java.util.UUID.fromString(jwt.getClaimAsString("sid"));
            sessions.requireValid(session, user);
            Set<Role> active =
                    jwt.getClaimAsStringList("roles").stream()
                            .map(Role::valueOf)
                            .collect(Collectors.toSet());
            if (user.getStatus() != AccountStatus.ACTIVE
                    || user.getOnboardingStatus() != OnboardingStatus.COMPLETED
                    || version.longValue() != user.getAuthorizationVersion()) {
                throw invalid();
            }
            RolePolicy.requireActive(user.getRoles(), active);
            RolePolicy.requireActive(user.getRoles(), user.getDefaultActiveRoles());
            CurrentIdentity identity =
                    edu.hcmute.brewskill.identity.mapper.IdentityMapper.current(user, active)
                            .withSession(session);
            Set<GrantedAuthority> authorities =
                    active.stream()
                            .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                            .collect(Collectors.toSet());
            return new UsernamePasswordAuthenticationToken(identity, null, authorities);
        } catch (IllegalArgumentException
                | NullPointerException
                | edu.hcmute.brewskill.identity.service.AuthenticationFailure exception) {
            throw invalid();
        }
    }

    private OAuth2AuthenticationException invalid() {
        return new OAuth2AuthenticationException(
                new OAuth2Error("invalid_token"), "The authenticated identity is no longer valid.");
    }
}
