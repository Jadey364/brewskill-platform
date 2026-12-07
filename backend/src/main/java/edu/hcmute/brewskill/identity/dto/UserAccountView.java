package edu.hcmute.brewskill.identity.dto;

import edu.hcmute.brewskill.identity.domain.AccountStatus;
import edu.hcmute.brewskill.identity.domain.OnboardingStatus;
import edu.hcmute.brewskill.identity.domain.Role;
import java.time.Instant;

public record UserAccountView(
        Long id,
        String fullName,
        String username,
        String email,
        Role role,
        AccountStatus status,
        OnboardingStatus onboardingStatus,
        Instant createdAt,
        long version,
        java.util.Set<String> signInMethods,
        Instant lastLoginAt) {}
