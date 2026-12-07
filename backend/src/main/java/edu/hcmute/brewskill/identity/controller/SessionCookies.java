package edu.hcmute.brewskill.identity.controller;

import edu.hcmute.brewskill.identity.config.AuthenticationProperties;
import edu.hcmute.brewskill.identity.dto.LoginResult;
import edu.hcmute.brewskill.identity.service.SessionService;
import jakarta.servlet.http.*;
import java.time.*;
import org.springframework.http.*;
import org.springframework.stereotype.Component;

/** HTTP cookie delivery stays outside the credential DTO and application services. */
@Component
public class SessionCookies {
    public static final String NAME = "BREWSKILL_REFRESH";
    private final AuthenticationProperties properties;
    private final Clock clock;
    private final SessionService sessions;

    public SessionCookies(
            AuthenticationProperties properties, Clock clock, SessionService sessions) {
        this.properties = properties;
        this.clock = clock;
        this.sessions = sessions;
    }

    public static ResponseCookie.ResponseCookieBuilder cookie(boolean secure, String raw) {
        return ResponseCookie.from(NAME, raw)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path("/api/auth");
    }

    public LoginResult write(
            LoginResult result, HttpServletRequest request, HttpServletResponse response) {
        if (result.refresh() != null) {
            var ticket = result.refresh();
            var cookie = cookie(properties.cookieSecure(), ticket.raw());
            if (ticket.remember())
                cookie.maxAge(
                        Math.max(
                                0,
                                Duration.between(clock.instant(), ticket.expiresAt()).toSeconds()));
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.build().toString());
        } else if (result.onboardingToken() != null) {
            if (request.getCookies() != null)
                for (var previous : request.getCookies())
                    if (NAME.equals(previous.getName())) sessions.logout(previous.getValue());
            response.addHeader(
                    HttpHeaders.SET_COOKIE,
                    cookie(properties.cookieSecure(), "").maxAge(0).build().toString());
        }
        return result;
    }
}
