package edu.hcmute.brewskill.identity.controller;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.service.AuthenticationService;
import edu.hcmute.brewskill.identity.service.CurrentIdentityFacade;
import jakarta.validation.Valid;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {
    private final AuthenticationService authentication;
    private final CurrentIdentityFacade identities;

    public AuthenticationController(
            AuthenticationService authentication, CurrentIdentityFacade identities) {
        this.authentication = authentication;
        this.identities = identities;
    }

    @GetMapping("/csrf")
    public ApiResponse<CsrfDetails> csrf(CsrfToken token) {
        return ApiResponse.success(new CsrfDetails(token.getToken(), token.getHeaderName()));
    }

    @PostMapping("/login")
    public ApiResponse<LoginResult> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authentication.login(request));
    }

    @GetMapping("/me")
    public ApiResponse<CurrentIdentity> currentIdentity() {
        return ApiResponse.success(identities.requireCurrentIdentity());
    }

    public record CsrfDetails(String token, String headerName) {}
}
