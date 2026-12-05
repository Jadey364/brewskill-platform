package edu.hcmute.brewskill.identity.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import edu.hcmute.brewskill.identity.domain.OnboardingStatus;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record LoginResult(
        String accessToken,
        String tokenType,
        long expiresIn,
        CurrentIdentity user,
        String onboardingToken,
        OnboardingStatus onboardingStatus,
        ManagerRequestView approval,
        @com.fasterxml.jackson.annotation.JsonIgnore
                edu.hcmute.brewskill.identity.security.RefreshSessions.Ticket refresh) {
    public LoginResult(
            String accessToken,
            String tokenType,
            long expiresIn,
            CurrentIdentity user,
            String onboardingToken,
            OnboardingStatus onboardingStatus,
            ManagerRequestView approval) {
        this(
                accessToken,
                tokenType,
                expiresIn,
                user,
                onboardingToken,
                onboardingStatus,
                approval,
                null);
    }

    public LoginResult(String accessToken, String tokenType, long expiresIn, CurrentIdentity user) {
        this(accessToken, tokenType, expiresIn, user, null, OnboardingStatus.COMPLETED, null);
    }

    @Override
    public String toString() {
        return "LoginResult[redacted]";
    }
}
