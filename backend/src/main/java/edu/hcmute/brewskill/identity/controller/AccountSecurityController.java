package edu.hcmute.brewskill.identity.controller;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.dto.AccountSecurityRequests.*;
import edu.hcmute.brewskill.identity.service.AccountSecurityService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AccountSecurityController {
    private final AccountSecurityService security;
    private final edu.hcmute.brewskill.identity.config.AuthenticationProperties auth;

    public AccountSecurityController(
            AccountSecurityService security,
            edu.hcmute.brewskill.identity.config.AuthenticationProperties auth) {
        this.security = security;
        this.auth = auth;
    }

    @PostMapping({"/me/email/challenges", "/me/email/resend"})
    public ApiResponse<Challenge> link(
            @Valid @RequestBody Link input,
            @CookieValue(name = "BREWSKILL_REAUTH", required = false) String proof,
            HttpServletRequest request) {
        return ApiResponse.success(security.link(input, proof, request.getRemoteAddr()));
    }

    @PostMapping("/me/email/verify")
    public ApiResponse<LoginResult> verifyEmail(
            @Valid @RequestBody Verification input, HttpServletRequest request) {
        return ApiResponse.success(security.verifyEmail(input, request.getRemoteAddr()));
    }

    @DeleteMapping("/me/email")
    public ApiResponse<LoginResult> remove(
            @Valid @RequestBody Reauthenticate input,
            @CookieValue(name = "BREWSKILL_REAUTH", required = false) String proof,
            HttpServletRequest request) {
        return ApiResponse.success(security.removeEmail(input, proof, request.getRemoteAddr()));
    }

    @PostMapping("/recovery/request")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ApiResponse<Challenge> recover(
            @Valid @RequestBody Recovery input, HttpServletRequest request) {
        return ApiResponse.success(security.recover(input, request.getRemoteAddr()));
    }

    @PostMapping("/recovery/verify")
    public ApiResponse<ResetAuthorization> verifyRecovery(
            @Valid @RequestBody Verification input, HttpServletRequest request) {
        return ApiResponse.success(security.verifyRecovery(input, request.getRemoteAddr()));
    }

    @PostMapping("/recovery/reset")
    public ApiResponse<ProfileController.Notice> reset(
            @Valid @RequestBody Reset input,
            HttpServletRequest request,
            jakarta.servlet.http.HttpServletResponse response) {
        security.reset(input, request.getRemoteAddr());
        response.addHeader(
                org.springframework.http.HttpHeaders.SET_COOKIE,
                SessionCookies.cookie(auth.cookieSecure(), "").maxAge(0).build().toString());
        return ApiResponse.success(
                new ProfileController.Notice("Password reset. Sign in with your new password."));
    }
}
