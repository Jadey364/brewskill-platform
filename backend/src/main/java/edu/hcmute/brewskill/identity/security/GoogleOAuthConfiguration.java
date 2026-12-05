package edu.hcmute.brewskill.identity.security;

import edu.hcmute.brewskill.identity.config.*;
import edu.hcmute.brewskill.identity.service.*;
import jakarta.servlet.http.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.http.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.registration.*;
import org.springframework.security.oauth2.client.web.*;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.core.oidc.IdTokenClaimNames;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.NullSecurityContextRepository;

@Configuration
@ConditionalOnProperty(prefix = "brewskill.google", name = "enabled", havingValue = "true")
public class GoogleOAuthConfiguration {
    @Bean
    ClientRegistrationRepository googleClients(GoogleProperties properties) {
        return new InMemoryClientRegistrationRepository(
                ClientRegistration.withRegistrationId("google")
                        .clientId(properties.clientId())
                        .clientSecret(properties.clientSecret())
                        .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                        .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                        .redirectUri(properties.origin() + "/api/login/oauth2/code/google")
                        .scope("openid", "email", "profile")
                        .authorizationUri("https://accounts.google.com/o/oauth2/v2/auth")
                        .tokenUri("https://oauth2.googleapis.com/token")
                        .jwkSetUri("https://www.googleapis.com/oauth2/v3/certs")
                        .issuerUri("https://accounts.google.com")
                        .userInfoUri("https://openidconnect.googleapis.com/v1/userinfo")
                        .userNameAttributeName(IdTokenClaimNames.SUB)
                        .clientName("Google")
                        .build());
    }

    @Bean
    @Order(0)
    SecurityFilterChain googleEndpoints(
            HttpSecurity http,
            ClientRegistrationRepository clients,
            GoogleProperties properties,
            AuthenticationProperties auth,
            GoogleLoginHandlers handlers)
            throws Exception {
        var resolver =
                new DefaultOAuth2AuthorizationRequestResolver(clients, "/oauth2/authorization");
        resolver.setAuthorizationRequestCustomizer(
                OAuth2AuthorizationRequestCustomizers.withPkce());
        OAuth2AuthorizationRequestResolver requests =
                new OAuth2AuthorizationRequestResolver() {
                    private org.springframework.security.oauth2.core.endpoint
                                    .OAuth2AuthorizationRequest
                            prepare(
                                    HttpServletRequest request,
                                    org.springframework.security.oauth2.core.endpoint
                                                    .OAuth2AuthorizationRequest
                                            original) {
                        if (original == null) return null;
                        boolean reauth = "true".equals(request.getParameter("reauth"));
                        request.getSession().setAttribute("BREWSKILL_REAUTH_REQUEST", reauth);
                        request.getSession()
                                .setAttribute(
                                        "BREWSKILL_REMEMBER_REQUEST",
                                        "true".equals(request.getParameter("remember")));
                        if (!reauth) return original;
                        return org.springframework.security.oauth2.core.endpoint
                                .OAuth2AuthorizationRequest.from(original)
                                .additionalParameters(
                                        values -> {
                                            values.put("max_age", 0);
                                            values.put("prompt", "select_account");
                                            values.put(
                                                    "claims",
                                                    "{\"id_token\":{\"auth_time\":{\"essential\":true}}}");
                                        })
                                .build();
                    }

                    @Override
                    public org.springframework.security.oauth2.core.endpoint
                                    .OAuth2AuthorizationRequest
                            resolve(HttpServletRequest request) {
                        return prepare(request, resolver.resolve(request));
                    }

                    @Override
                    public org.springframework.security.oauth2.core.endpoint
                                    .OAuth2AuthorizationRequest
                            resolve(HttpServletRequest request, String registration) {
                        return prepare(request, resolver.resolve(request, registration));
                    }
                };
        var authorizedClients = new HttpSessionOAuth2AuthorizedClientRepository();
        var oidcUsers =
                new org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService();
        return http.securityMatcher("/oauth2/authorization/google", "/login/oauth2/code/google")
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .securityContext(
                        context ->
                                context.securityContextRepository(
                                        new NullSecurityContextRepository()))
                .requestCache(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(
                        rules ->
                                rules.requestMatchers(
                                                HttpMethod.GET,
                                                "/oauth2/authorization/google",
                                                "/login/oauth2/code/google")
                                        .permitAll()
                                        .anyRequest()
                                        .denyAll())
                .oauth2Login(
                        oauth ->
                                oauth.loginPage(properties.origin() + "/login")
                                        .authorizedClientRepository(authorizedClients)
                                        .userInfoEndpoint(
                                                endpoint ->
                                                        endpoint.oidcUserService(
                                                                request -> {
                                                                    String subject =
                                                                            request.getIdToken()
                                                                                    .getSubject();
                                                                    if (subject == null
                                                                            || subject.isBlank())
                                                                        throw new OAuth2AuthenticationException(
                                                                                new OAuth2Error(
                                                                                        "invalid_id_token"));
                                                                    return oidcUsers.loadUser(
                                                                            request);
                                                                }))
                                        .authorizationEndpoint(
                                                endpoint ->
                                                        endpoint.authorizationRequestResolver(
                                                                requests))
                                        .successHandler(handlers)
                                        .failureHandler(handlers))
                .build();
    }
}
