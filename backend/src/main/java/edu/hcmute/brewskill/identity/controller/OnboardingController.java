package edu.hcmute.brewskill.identity.controller;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.service.OnboardingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth/onboarding")
public class OnboardingController {
    private final OnboardingService onboarding;

    public OnboardingController(OnboardingService onboarding) {
        this.onboarding = onboarding;
    }

    @GetMapping
    public ApiResponse<OnboardingState> state(
            @RequestHeader(value = "X-Onboarding-Token", required = false) String token) {
        return ApiResponse.success(onboarding.state(token));
    }

    @PostMapping("/roles")
    public ApiResponse<LoginResult> select(
            @RequestHeader(value = "X-Onboarding-Token", required = false) String token,
            @Valid @RequestBody RoleSelection selection) {
        return ApiResponse.success(onboarding.select(token, selection));
    }
}
