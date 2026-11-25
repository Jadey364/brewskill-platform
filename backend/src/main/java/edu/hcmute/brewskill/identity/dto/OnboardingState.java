package edu.hcmute.brewskill.identity.dto;

import edu.hcmute.brewskill.identity.domain.OnboardingStatus;

public record OnboardingState(OnboardingStatus onboardingStatus, ManagerRequestView approval) {}
