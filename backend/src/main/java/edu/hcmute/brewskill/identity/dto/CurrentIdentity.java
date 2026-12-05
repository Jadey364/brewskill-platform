package edu.hcmute.brewskill.identity.dto;

import edu.hcmute.brewskill.identity.domain.AccountStatus;
import edu.hcmute.brewskill.identity.domain.Role;
import java.util.Set;

public record CurrentIdentity(
        Long userId,
        String username,
        String fullName,
        Set<Role> assignedRoles,
        Set<Role> activeRoles,
        AccountStatus status,
        Set<Role> defaultActiveRoles,
        edu.hcmute.brewskill.identity.domain.OnboardingStatus onboardingStatus,
        String email,
        java.time.Instant createdAt,
        Set<String> signInMethods,
        String avatarUrl,
        @com.fasterxml.jackson.annotation.JsonIgnore long authenticatedVersion,
        java.time.Instant emailVerifiedAt,
        @com.fasterxml.jackson.annotation.JsonIgnore java.util.UUID sessionId) {
    public CurrentIdentity(
            Long id,
            String username,
            String fullName,
            Set<Role> assigned,
            Set<Role> active,
            AccountStatus status) {
        this(
                id,
                username,
                fullName,
                assigned,
                active,
                status,
                active,
                edu.hcmute.brewskill.identity.domain.OnboardingStatus.COMPLETED,
                null,
                null,
                Set.of(),
                null,
                0,
                null,
                null);
    }

    public CurrentIdentity withSession(java.util.UUID session) {
        return new CurrentIdentity(
                userId,
                username,
                fullName,
                assignedRoles,
                activeRoles,
                status,
                defaultActiveRoles,
                onboardingStatus,
                email,
                createdAt,
                signInMethods,
                avatarUrl,
                authenticatedVersion,
                emailVerifiedAt,
                session);
    }

    public CurrentIdentity {
        signInMethods = Set.copyOf(signInMethods);
        defaultActiveRoles = Set.copyOf(defaultActiveRoles);
        assignedRoles = Set.copyOf(assignedRoles);
        activeRoles = Set.copyOf(activeRoles);
    }
}
