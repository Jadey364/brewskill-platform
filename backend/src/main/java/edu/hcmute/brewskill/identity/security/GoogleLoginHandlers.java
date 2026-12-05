package edu.hcmute.brewskill.identity.security;

import edu.hcmute.brewskill.identity.config.*;
import edu.hcmute.brewskill.identity.service.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.*;
import org.springframework.stereotype.Component;

@Component
public class GoogleLoginHandlers
        implements AuthenticationSuccessHandler, AuthenticationFailureHandler {
    private final GoogleProperties properties;
    private final AuthenticationProperties auth;
    private final GoogleIdentityService identities;

    public GoogleLoginHandlers(
            GoogleProperties properties,
            AuthenticationProperties auth,
            GoogleIdentityService identities) {
        this.properties = properties;
        this.auth = auth;
        this.identities = identities;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException {
        try {
            if (!(authentication.getPrincipal() instanceof OidcUser identity))
                throw new AuthenticationFailure(
                        401, "GOOGLE_IDENTITY_INVALID", "Google identity is required.");
            boolean reauth =
                    request.getSession(false) != null
                            && Boolean.TRUE.equals(
                                    request.getSession(false)
                                            .getAttribute("BREWSKILL_REAUTH_REQUEST"));
            boolean remember =
                    request.getSession(false) != null
                            && Boolean.TRUE.equals(
                                    request.getSession(false)
                                            .getAttribute("BREWSKILL_REMEMBER_REQUEST"));
            String raw =
                    reauth
                            ? identities.reauthenticate(identity)
                            : identities.handoff(identity, remember);
            clear(request);
            response.addHeader(
                    HttpHeaders.SET_COOKIE,
                    ResponseCookie.from(reauth ? "BREWSKILL_REAUTH" : "BREWSKILL_HANDOFF", raw)
                            .path(reauth ? "/api/auth/me/email" : "/api/auth/google")
                            .httpOnly(true)
                            .secure(auth.cookieSecure())
                            .sameSite("Lax")
                            .maxAge(reauth ? 300 : 60)
                            .build()
                            .toString());
            response.sendRedirect(
                    properties.origin()
                            + (reauth
                                    ? "/profile?identityConfirmed=true"
                                    : "/auth/google/complete"));
        } catch (AuthenticationFailure failure) {
            fail(
                    request,
                    response,
                    "GOOGLE_EMAIL_CONFLICT".equals(failure.code())
                            ? "email_conflict"
                            : "identity_failed");
        } catch (RuntimeException failure) {
            fail(request, response, "identity_failed");
        }
    }

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException failure)
            throws IOException {
        fail(request, response, "provider_failed");
    }

    private void fail(HttpServletRequest request, HttpServletResponse response, String code)
            throws IOException {
        clear(request);
        response.sendRedirect(properties.origin() + "/login?oauth_error=" + code);
    }

    private void clear(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        SecurityContextHolder.clearContext();
    }
}
