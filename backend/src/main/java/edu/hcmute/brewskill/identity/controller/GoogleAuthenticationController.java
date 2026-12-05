package edu.hcmute.brewskill.identity.controller;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.identity.config.*;
import edu.hcmute.brewskill.identity.dto.LoginResult;
import edu.hcmute.brewskill.identity.service.AuthenticationCompletion;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth/google")
public class GoogleAuthenticationController {
    private final GoogleProperties properties;
    private final AuthenticationProperties auth;
    private final AuthenticationCompletion completion;
    private final SessionCookies cookies;

    public GoogleAuthenticationController(
            GoogleProperties properties,
            AuthenticationProperties auth,
            AuthenticationCompletion completion,
            SessionCookies cookies) {
        this.properties = properties;
        this.auth = auth;
        this.completion = completion;
        this.cookies = cookies;
    }

    @GetMapping("/config")
    public ApiResponse<Availability> config() {
        return ApiResponse.success(new Availability(properties.enabled()));
    }

    @PostMapping("/exchange")
    public ApiResponse<LoginResult> exchange(
            @CookieValue(name = "BREWSKILL_HANDOFF", required = false) String token,
            HttpServletResponse response,
            jakarta.servlet.http.HttpServletRequest request) {
        response.addHeader(
                HttpHeaders.SET_COOKIE,
                ResponseCookie.from("BREWSKILL_HANDOFF", "")
                        .path("/api/auth/google")
                        .httpOnly(true)
                        .secure(auth.cookieSecure())
                        .sameSite("Lax")
                        .maxAge(0)
                        .build()
                        .toString());
        return ApiResponse.success(
                cookies.write(completion.exchangeGoogle(token), request, response));
    }

    public record Availability(boolean enabled) {}
}
