package edu.hcmute.brewskill.identity.service.impl;

import edu.hcmute.brewskill.identity.dao.*;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.entity.*;
import edu.hcmute.brewskill.identity.security.*;
import edu.hcmute.brewskill.identity.service.*;
import java.time.*;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OnboardingServiceImpl implements OnboardingService, AuthenticationCompletion {
    private final UserRepository users;
    private final ManagerRequestRepository requests;
    private final IdentityContexts contexts;
    private final AccessTokenService tokens;
    private final Clock clock;

    public OnboardingServiceImpl(
            UserRepository users,
            ManagerRequestRepository requests,
            IdentityContexts contexts,
            AccessTokenService tokens,
            Clock clock) {
        this.users = users;
        this.requests = requests;
        this.contexts = contexts;
        this.tokens = tokens;
        this.clock = clock;
    }

    @Override
    public LoginResult complete(Long id, long expectedVersion) {
        return complete(id, expectedVersion, false);
    }

    @Override
    public LoginResult complete(Long id, long expectedVersion, boolean remember) {
        User user = lock(id);
        if (user.getAuthorizationVersion() != expectedVersion) throw IdentityContexts.invalid();
        users.recordLogin(user.getId(), clock.instant());
        return result(user, remember, "PASSWORD");
    }

    @Override
    public LoginResult exchangeGoogle(String raw) {
        User user = lock(contexts.identify(raw, "GOOGLE_HANDOFF"));
        boolean remember = contexts.remember(raw);
        contexts.validate(raw, user, "GOOGLE_HANDOFF", true);
        users.recordLogin(user.getId(), clock.instant());
        return result(user, remember, "GOOGLE");
    }

    @Override
    public OnboardingState state(String raw) {
        User user = restricted(raw, false);
        return new OnboardingState(user.getOnboardingStatus(), latest(user));
    }

    @Override
    public LoginResult select(String raw, RoleSelection selection) {
        boolean remember = contexts.remember(raw);
        User user = restricted(raw, true);
        if (user.getOnboardingStatus() != OnboardingStatus.NOT_SELECTED) throw conflict();
        Set<Role> roles = selection.roles();
        try {
            RolePolicy.requireCompatible(roles);
            if (roles.contains(Role.ADMIN)) throw new IllegalArgumentException();
            if (roles.equals(Set.of(Role.MANAGER))) {
                user.requestManager();
                requests.saveAndFlush(new ManagerRoleRequest(user.getId(), clock.instant()));
            } else user.selectRoles(roles);
        } catch (IllegalArgumentException error) {
            throw new AuthenticationFailure(
                    400,
                    "INVALID_ROLE_SELECTION",
                    "Choose exactly one role: Barista, Trainer, or Manager.");
        }
        users.saveAndFlush(user);
        return result(user, remember, user.hasLocalPassword() ? "PASSWORD" : "GOOGLE");
    }

    private User restricted(String raw, boolean consume) {
        User user = lock(contexts.identify(raw, "ONBOARDING"));
        contexts.validate(raw, user, "ONBOARDING", consume);
        if (user.getOnboardingStatus() == OnboardingStatus.COMPLETED)
            throw IdentityContexts.invalid();
        return user;
    }

    private User lock(Long id) {
        users.lockIdentity(id).orElseThrow(IdentityContexts::invalid);
        User user = users.findById(id).orElseThrow(IdentityContexts::invalid);
        if (user.getStatus() != AccountStatus.ACTIVE)
            throw new AuthenticationFailure(
                    403,
                    "ACCOUNT_UNAVAILABLE",
                    "Your account is locked or inactive. Please contact the administrator.");
        return user;
    }

    private LoginResult result(User user, boolean remember, String method) {
        if (user.getOnboardingStatus() == OnboardingStatus.COMPLETED) {
            Set<Role> active;
            try {
                active = RolePolicy.requireActive(user.getRoles(), user.getDefaultActiveRoles());
            } catch (IllegalArgumentException error) {
                throw new AuthenticationFailure(
                        403,
                        "INVALID_ROLE_ASSIGNMENT",
                        "Your account roles require administrator review.");
            }
            return tokens.issue(
                    edu.hcmute.brewskill.identity.mapper.IdentityMapper.current(user, active),
                    user.getAuthorizationVersion(),
                    remember,
                    method);
        }
        if (!user.getRoles().isEmpty() || !user.getDefaultActiveRoles().isEmpty()) throw conflict();
        String raw = contexts.issue(user, "ONBOARDING", Duration.ofMinutes(5), remember);
        return new LoginResult(
                null, null, 300, null, raw, user.getOnboardingStatus(), latest(user));
    }

    private ManagerRequestView latest(User user) {
        return requests.findFirstByUserIdOrderByIdDesc(user.getId())
                .map(r -> ManagerRequestViews.of(r, user))
                .orElse(null);
    }

    private AuthenticationFailure conflict() {
        return new AuthenticationFailure(
                409,
                "ONBOARDING_CONFLICT",
                "The account onboarding state has changed. Please sign in again.");
    }
}
