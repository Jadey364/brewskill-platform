package edu.hcmute.brewskill.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.hcmute.brewskill.common.response.ErrorResponse;
import edu.hcmute.brewskill.identity.config.AuthenticationProperties;
import edu.hcmute.brewskill.identity.security.IdentityJwtAuthenticationConverter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
public class SecurityConfig {
    @Bean
    @Order(1)
    SecurityFilterChain credentialEndpoints(
            HttpSecurity http, ObjectMapper mapper, AuthenticationProperties properties)
            throws Exception {
        CookieCsrfTokenRepository csrf = new CookieCsrfTokenRepository();
        csrf.setCookiePath("/api");
        csrf.setCookieCustomizer(
                cookie -> cookie.httpOnly(true).secure(properties.cookieSecure()).sameSite("Lax"));
        return baseline(http, mapper)
                .securityMatcher(
                        request -> {
                            String path =
                                    request.getRequestURI()
                                            .substring(request.getContextPath().length());
                            return switch (path) {
                                case "/auth/refresh",
                                        "/auth/logout",
                                        "/auth/recovery/request",
                                        "/auth/recovery/verify",
                                        "/auth/recovery/reset" ->
                                        "POST".equals(request.getMethod());
                                case "/auth/csrf",
                                        "/auth/login",
                                        "/auth/register",
                                        "/auth/onboarding",
                                        "/auth/onboarding/roles",
                                        "/auth/google/config",
                                        "/auth/google/exchange" ->
                                        true;
                                default -> false;
                            };
                        })
                .csrf(config -> config.csrfTokenRepository(csrf))
                .authorizeHttpRequests(
                        auth ->
                                auth.requestMatchers(
                                                HttpMethod.GET,
                                                "/auth/csrf",
                                                "/auth/onboarding",
                                                "/auth/google/config")
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.POST,
                                                "/auth/login",
                                                "/auth/refresh",
                                                "/auth/logout",
                                                "/auth/recovery/request",
                                                "/auth/recovery/verify",
                                                "/auth/recovery/reset",
                                                "/auth/register",
                                                "/auth/onboarding/roles",
                                                "/auth/google/exchange")
                                        .permitAll()
                                        .anyRequest()
                                        .denyAll())
                .build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain resourceEndpoints(
            HttpSecurity http,
            ObjectMapper mapper,
            JwtDecoder decoder,
            IdentityJwtAuthenticationConverter identities)
            throws Exception {
        return baseline(http, mapper)
                .authorizeHttpRequests(
                        auth ->
                                auth.requestMatchers(HttpMethod.GET, "/health")
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/learning/practical-media",
                                                "/learning/practical-media/{id}/file",
                                                "/learning/library",
                                                "/learning/library/{id:[0-9]+}",
                                                "/learning/library/{id:[0-9]+}/versions/{v:[0-9]+}/media/{kind}",
                                                "/learning/programs/{program:[0-9]+}/usages")
                                        .hasAnyRole("TRAINER", "MANAGER")
                                        .requestMatchers(
                                                HttpMethod.POST,
                                                "/learning/practical-media",
                                                "/learning/library/{id:[0-9]+}/practical-generation",
                                                "/learning/library",
                                                "/learning/library/{id:[0-9]+}/generation",
                                                "/learning/library/{id:[0-9]+}/generation/retry",
                                                "/learning/library/{id:[0-9]+}/review",
                                                "/learning/programs/{program:[0-9]+}/usages",
                                                "/learning/programs/{program:[0-9]+}/usages/{id:[0-9]+}/decision")
                                        .hasAnyRole("TRAINER", "MANAGER")
                                        .requestMatchers(
                                                HttpMethod.POST,
                                                "/learning/practical-media/{id}/review")
                                        .hasRole("MANAGER")
                                        .requestMatchers(
                                                HttpMethod.PUT, "/learning/library/{id:[0-9]+}")
                                        .hasAnyRole("TRAINER", "MANAGER")
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/learning/learner/{program:[0-9]+}",
                                                "/learning/learner/{program:[0-9]+}/{usage:[0-9]+}",
                                                "/learning/learner/{program:[0-9]+}/{usage:[0-9]+}/media/{kind}",
                                                "/learning/learner/{program:[0-9]+}/{usage:[0-9]+}/attempts",
                                                "/learning/learner/{program:[0-9]+}/{usage:[0-9]+}/attempts/{id:[0-9]+}",
                                                "/learning/learner/{program:[0-9]+}/{usage:[0-9]+}/attempts/{id:[0-9]+}/result")
                                        .hasRole("BARISTA")
                                        .requestMatchers(
                                                HttpMethod.POST,
                                                "/learning/learner/{program:[0-9]+}/{usage:[0-9]+}/progress",
                                                "/learning/learner/{program:[0-9]+}/{usage:[0-9]+}/attempts",
                                                "/learning/learner/{program:[0-9]+}/{usage:[0-9]+}/attempts/{id:[0-9]+}/submit")
                                        .hasRole("BARISTA")
                                        .requestMatchers(
                                                HttpMethod.PUT, "/training-programs/{id:[0-9]+}")
                                        .hasAnyRole("TRAINER", "MANAGER")
                                        .requestMatchers(
                                                HttpMethod.POST,
                                                "/training-programs/{id:[0-9]+}/lifecycle",
                                                "/training-programs/{id:[0-9]+}/deadline",
                                                "/training-programs/{id:[0-9]+}/duplicate",
                                                "/training-programs/{id:[0-9]+}/materials")
                                        .hasAnyRole("TRAINER", "MANAGER")
                                        .requestMatchers(
                                                HttpMethod.PUT,
                                                "/training-programs/{id:[0-9]+}/materials/{materialId:[0-9]+}",
                                                "/training-programs/{id:[0-9]+}/materials/{materialId:[0-9]+}/document")
                                        .hasAnyRole("TRAINER", "MANAGER")
                                        .requestMatchers(
                                                HttpMethod.DELETE,
                                                "/training-programs/{id:[0-9]+}/materials/{materialId:[0-9]+}")
                                        .hasAnyRole("TRAINER", "MANAGER")
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/training-programs/{id:[0-9]+}/materials",
                                                "/training-programs/{id:[0-9]+}/materials/{materialId:[0-9]+}/document",
                                                "/training-programs/{id:[0-9]+}/progress")
                                        .hasAnyRole("TRAINER", "MANAGER", "BARISTA")
                                        .requestMatchers(HttpMethod.POST, "/training-programs")
                                        .hasAnyRole("TRAINER", "MANAGER")
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/training-programs",
                                                "/training-programs/{id:[0-9]+}")
                                        .hasAnyRole("TRAINER", "MANAGER")
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/training/my-programs",
                                                "/training/my-programs/{id:[0-9]+}",
                                                "/training/assignment-notices")
                                        .hasRole("BARISTA")
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/training-programs/assignment-options/baristas")
                                        .hasAnyRole("TRAINER", "MANAGER")
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/training-programs/assignment-options/trainers")
                                        .hasRole("MANAGER")
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/users",
                                                "/users/statistics",
                                                "/users/audit-logs",
                                                "/users/{id}")
                                        .hasRole("ADMIN")
                                        .requestMatchers(
                                                HttpMethod.POST,
                                                "/users/{id}/lock",
                                                "/users/{id}/unlock",
                                                "/users/{id}/deactivate",
                                                "/users/{id}/reactivate",
                                                "/users/{id}/role")
                                        .hasRole("ADMIN")
                                        .requestMatchers(
                                                "/auth/manager-requests",
                                                "/auth/manager-requests/*/approve",
                                                "/auth/manager-requests/*/reject")
                                        .hasRole("ADMIN")
                                        .requestMatchers(
                                                HttpMethod.GET, "/auth/me", "/auth/me/avatar")
                                        .hasAnyRole("BARISTA", "TRAINER", "MANAGER", "ADMIN")
                                        .requestMatchers(
                                                HttpMethod.POST,
                                                "/auth/me/email/challenges",
                                                "/auth/me/email/resend",
                                                "/auth/me/email/verify")
                                        .hasAnyRole("BARISTA", "TRAINER", "MANAGER", "ADMIN")
                                        .requestMatchers(HttpMethod.DELETE, "/auth/me/email")
                                        .hasAnyRole("BARISTA", "TRAINER", "MANAGER", "ADMIN")
                                        .requestMatchers(HttpMethod.PATCH, "/auth/me")
                                        .hasAnyRole("BARISTA", "TRAINER", "MANAGER", "ADMIN")
                                        .requestMatchers(HttpMethod.POST, "/auth/me/password")
                                        .hasAnyRole("BARISTA", "TRAINER", "MANAGER", "ADMIN")
                                        .requestMatchers(HttpMethod.PUT, "/auth/me/avatar")
                                        .hasAnyRole("BARISTA", "TRAINER", "MANAGER", "ADMIN")
                                        .requestMatchers(HttpMethod.DELETE, "/auth/me/avatar")
                                        .hasAnyRole("BARISTA", "TRAINER", "MANAGER", "ADMIN")
                                        .requestMatchers("/competency/skills")
                                        .hasAnyRole("BARISTA", "TRAINER", "MANAGER")
                                        .requestMatchers("/competency/**")
                                        .hasAnyRole("TRAINER", "MANAGER")
                                        .requestMatchers("/certificates/**")
                                        .authenticated()
                                        .requestMatchers(
                                                HttpMethod.POST,
                                                "/practice/evidence",
                                                "/practice/drafts",
                                                "/practice/drafts/*/submit")
                                        .hasRole("BARISTA")
                                        .requestMatchers(HttpMethod.PUT, "/practice/drafts/*")
                                        .hasRole("BARISTA")
                                        .requestMatchers(HttpMethod.DELETE, "/practice/drafts/*")
                                        .hasRole("BARISTA")
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/practice/drafts",
                                                "/practice/history")
                                        .hasRole("BARISTA")
                                        .requestMatchers(
                                                HttpMethod.GET, "/practice/evidence/*/media")
                                        .hasAnyRole("BARISTA", "TRAINER", "MANAGER")
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/practice/pending",
                                                "/practice/pending/*")
                                        .hasAnyRole("TRAINER", "MANAGER")
                                        .requestMatchers("/assessments/**")
                                        .hasRole("TRAINER") // Only Trainer assesses
                                        .requestMatchers(HttpMethod.GET, "/analytics/my-profile")
                                        .hasRole("BARISTA")
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/analytics/baristas",
                                                "/analytics/baristas/{id:[0-9]+}",
                                                "/analytics/overview")
                                        .hasAnyRole("TRAINER", "MANAGER")
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/recommendations/my-recommendations")
                                        .hasRole("BARISTA")
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/recommendations/baristas/{id:[0-9]+}")
                                        .hasAnyRole("TRAINER", "MANAGER")
                                        .anyRequest()
                                        .denyAll())
                .csrf(Customizer.withDefaults())
                .oauth2ResourceServer(
                        oauth ->
                                oauth.jwt(
                                                jwt ->
                                                        jwt.decoder(decoder)
                                                                .jwtAuthenticationConverter(
                                                                        identities))
                                        .authenticationEntryPoint(
                                                (request, response, exception) ->
                                                        writeError(
                                                                mapper,
                                                                request,
                                                                response,
                                                                401,
                                                                "UNAUTHORIZED",
                                                                "Authentication is required."))
                                        .accessDeniedHandler(
                                                (request, response, exception) ->
                                                        writeError(
                                                                mapper,
                                                                request,
                                                                response,
                                                                403,
                                                                "FORBIDDEN",
                                                                "Access is denied.")))
                .build();
    }

    private HttpSecurity baseline(HttpSecurity http, ObjectMapper mapper) throws Exception {
        return http.sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .exceptionHandling(
                        errors ->
                                errors.authenticationEntryPoint(
                                                (request, response, exception) ->
                                                        writeError(
                                                                mapper,
                                                                request,
                                                                response,
                                                                401,
                                                                "UNAUTHORIZED",
                                                                "Authentication is required."))
                                        .accessDeniedHandler(
                                                (request, response, exception) ->
                                                        writeError(
                                                                mapper,
                                                                request,
                                                                response,
                                                                403,
                                                                "FORBIDDEN",
                                                                "Access is denied.")));
    }

    private static void writeError(
            ObjectMapper mapper,
            HttpServletRequest request,
            HttpServletResponse response,
            int status,
            String code,
            String message)
            throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        mapper.writeValue(
                response.getOutputStream(),
                ErrorResponse.of(code, message, request.getRequestURI()));
    }
}
