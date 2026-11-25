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
        ManagerRequestView approval) {
    public LoginResult(String accessToken, String tokenType, long expiresIn, CurrentIdentity user) {
        this(accessToken, tokenType, expiresIn, user, null, OnboardingStatus.COMPLETED, null);
    }

    @Override
    public String toString() {
        return "LoginResult[redacted]";
    }
}
