package edu.hcmute.brewskill.identity.controller;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.identity.config.AuthenticationProperties;
import edu.hcmute.brewskill.identity.dto.LoginResult;
import edu.hcmute.brewskill.identity.service.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class SessionController {
    private final SessionService sessions;
    private final AuthenticationProperties properties;
    private final SessionCookies cookies;

    public SessionController(
            SessionService sessions, AuthenticationProperties properties, SessionCookies cookies) {
        this.sessions = sessions;
        this.properties = properties;
        this.cookies = cookies;
    }

    @PostMapping("/refresh")
    public ApiResponse<LoginResult> refresh(
            @CookieValue(name = SessionCookies.NAME, required = false) String raw,
            HttpServletResponse response,
            jakarta.servlet.http.HttpServletRequest request) {
        try {
            return ApiResponse.success(cookies.write(sessions.refresh(raw), request, response));
        } catch (AuthenticationFailure error) {
            clear(response);
            throw error;
        }
    }

    @PostMapping("/logout")
    public ApiResponse<ProfileController.Notice> logout(
            @CookieValue(name = SessionCookies.NAME, required = false) String raw,
            HttpServletResponse response) {
        sessions.logout(raw);
        clear(response);
        return ApiResponse.success(new ProfileController.Notice("You have been signed out."));
    }

    private void clear(HttpServletResponse response) {
        response.addHeader(
                HttpHeaders.SET_COOKIE,
                SessionCookies.cookie(properties.cookieSecure(), "").maxAge(0).build().toString());
    }
}
