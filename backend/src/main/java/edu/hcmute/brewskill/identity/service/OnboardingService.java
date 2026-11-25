package edu.hcmute.brewskill.identity.service;

import edu.hcmute.brewskill.identity.dto.*;

public interface OnboardingService {
    OnboardingState state(String challenge);

    LoginResult select(String challenge, RoleSelection selection);
}
