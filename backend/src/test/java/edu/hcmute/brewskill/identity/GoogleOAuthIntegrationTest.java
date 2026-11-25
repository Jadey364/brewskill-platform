package edu.hcmute.brewskill.identity;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.*;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.*;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.*;
import com.sun.net.httpserver.*;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.dto.RoleSelection;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.service.*;
import jakarta.servlet.http.Cookie;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.oauth2.client.registration.*;
import org.springframework.security.oauth2.core.*;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.*;

@SpringBootTest(
        properties = {
            "brewskill.google.enabled=true",
            "brewskill.google.client-id=simulated-client",
            "brewskill.google.client-secret=simulated-secret"
        })
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
@Import(GoogleOAuthIntegrationTest.ProviderConfiguration.class)
class GoogleOAuthIntegrationTest {
    static final ObjectMapper JSON = new ObjectMapper();
    static final RSAKey KEY = key();
    static final HttpServer PROVIDER = server();
    static volatile String subject, email, nonce, challenge;
    static volatile boolean verified, badNonce, pkceObserved;
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UserRepository users;
    @Autowired JdbcTemplate jdbc;
    @Autowired OnboardingService onboarding;
    @Autowired AuthenticationCompletion completion;

    @TestConfiguration
    static class ProviderConfiguration {
        @Bean
        @Primary
        ClientRegistrationRepository simulatedClients() {
            String origin = "http://127.0.0.1:" + PROVIDER.getAddress().getPort();
            return new InMemoryClientRegistrationRepository(
                    ClientRegistration.withRegistrationId("google")
                            .clientId("simulated-client")
                            .clientSecret("simulated-secret")
                            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                            .clientAuthenticationMethod(
                                    ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                            .redirectUri("http://localhost:8080/api/login/oauth2/code/google")
                            .scope("openid", "email", "profile")
                            .authorizationUri(origin + "/authorize")
                            .tokenUri(origin + "/token")
                            .jwkSetUri(origin + "/keys")
                            .issuerUri("https://accounts.google.com")
                            .userInfoUri(origin + "/userinfo")
                            .userNameAttributeName("sub")
                            .clientName("Google")
                            .build());
        }
    }

    static RSAKey key() {
        try {
            return new RSAKeyGenerator(2048).keyID("provider").generate();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    static HttpServer server() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext(
                    "/keys",
                    exchange -> respond(exchange, new JWKSet(KEY.toPublicJWK()).toString()));
            server.createContext(
                    "/userinfo",
                    exchange ->
                            respond(
                                    exchange,
                                    JSON.writeValueAsString(
                                            Map.of(
                                                    "sub",
                                                    subject,
                                                    "email",
                                                    email,
                                                    "email_verified",
                                                    verified,
                                                    "name",
                                                    "Google Candidate"))));
            server.createContext(
                    "/token",
                    exchange -> {
                        try {
                            Map<String, String> form =
                                    query(
                                            new String(
                                                    exchange.getRequestBody().readAllBytes(),
                                                    StandardCharsets.UTF_8));
                            String verifier = form.get("code_verifier");
                            pkceObserved =
                                    verifier != null
                                            && Base64.getUrlEncoder()
                                                    .withoutPadding()
                                                    .encodeToString(
                                                            MessageDigest.getInstance("SHA-256")
                                                                    .digest(
                                                                            verifier.getBytes(
                                                                                    StandardCharsets
                                                                                            .US_ASCII)))
                                                    .equals(challenge);
                            if (!pkceObserved) throw new IllegalStateException("PKCE missing");
                            Instant now = Instant.now();
                            JWTClaimsSet claims =
                                    new JWTClaimsSet.Builder()
                                            .issuer("https://accounts.google.com")
                                            .subject(subject)
                                            .audience("simulated-client")
                                            .issueTime(Date.from(now))
                                            .expirationTime(Date.from(now.plusSeconds(120)))
                                            .claim("nonce", badNonce ? "wrong-nonce" : nonce)
                                            .claim("email", email)
                                            .claim("email_verified", verified)
                                            .claim("name", "Google Candidate")
                                            .build();
                            SignedJWT token =
                                    new SignedJWT(
                                            new JWSHeader.Builder(JWSAlgorithm.RS256)
                                                    .keyID("provider")
                                                    .build(),
                                            claims);
                            token.sign(new RSASSASigner(KEY));
                            respond(
                                    exchange,
                                    JSON.writeValueAsString(
                                            Map.of(
                                                    "access_token",
                                                    "simulated-provider-access",
                                                    "token_type",
                                                    "Bearer",
                                                    "expires_in",
                                                    120,
                                                    "id_token",
                                                    token.serialize(),
                                                    "scope",
                                                    "openid email profile")));
                        } catch (Exception e) {
                            exchange.sendResponseHeaders(400, -1);
                            exchange.close();
                        }
                    });
            server.start();
            return server;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    static void respond(HttpExchange exchange, String body) throws java.io.IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    static Map<String, String> query(String query) {
        Map<String, String> result = new HashMap<>();
        for (String part : query.split("&")) {
            String[] pair = part.split("=", 2);
            result.put(
                    URLDecoder.decode(pair[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(pair.length > 1 ? pair[1] : "", StandardCharsets.UTF_8));
        }
        return result;
    }

    @BeforeEach
    void reset() {
        jdbc.update("DELETE FROM manager_role_requests");
        users.deleteAll();
        subject = "google-subject";
        email = "google@example.test";
        verified = true;
        badNonce = false;
        pkceObserved = false;
    }

    @AfterAll
    static void stop() {
        PROVIDER.stop(0);
    }

    MvcResult callback(boolean wrongState) throws Exception {
        var start =
                mvc.perform(
                                get("/api/oauth2/authorization/google")
                                        .contextPath("/api")
                                        .servletPath("/oauth2/authorization/google"))
                        .andExpect(status().is3xxRedirection())
                        .andReturn();
        var parameters = query(URI.create(start.getResponse().getRedirectedUrl()).getRawQuery());
        assertThat(parameters.get("redirect_uri"))
                .isEqualTo("http://localhost:8080/api/login/oauth2/code/google");
        nonce = parameters.get("nonce");
        challenge = parameters.get("code_challenge");
        assertThat(nonce).isNotBlank();
        assertThat(parameters.get("code_challenge_method")).isEqualTo("S256");
        MockHttpSession session = (MockHttpSession) start.getRequest().getSession(false);
        mvc.perform(
                        get("/api/auth/me")
                                .contextPath("/api")
                                .servletPath("/auth/me")
                                .session(session))
                .andExpect(status().isUnauthorized());
        return mvc.perform(
                        get("/api/login/oauth2/code/google")
                                .contextPath("/api")
                                .servletPath("/login/oauth2/code/google")
                                .session(session)
                                .param(
                                        "state",
                                        wrongState ? "forged-state" : parameters.get("state"))
                                .param("code", "simulated-code"))
                .andReturn();
    }

    String handoff() throws Exception {
        MvcResult result = callback(false);
        assertThat(result.getResponse().getRedirectedUrl())
                .isEqualTo("http://localhost:8080/auth/google/complete");
        assertThat(result.getResponse().getRedirectedUrl()).doesNotContain("token", "code=", "#");
        assertThat(result.getRequest().getSession(false)).isNull();
        assertThat(pkceObserved).isTrue();
        String cookie = result.getResponse().getHeader("Set-Cookie");
        assertThat(cookie).contains("HttpOnly", "SameSite=Lax", "Path=/api/auth/google");
        return cookie.substring(cookie.indexOf('=') + 1, cookie.indexOf(';'));
    }

    @Test
    void signedProviderFlowCreatesRoleFreeUserAndSingleUseCookieExchange() throws Exception {
        String raw = handoff();
        var csrf =
                mvc.perform(get("/api/auth/csrf").contextPath("/api").servletPath("/auth/csrf"))
                        .andReturn();
        var data = mapper.readTree(csrf.getResponse().getContentAsString()).path("data");
        var exchange =
                mvc.perform(
                                post("/api/auth/google/exchange")
                                        .contextPath("/api")
                                        .servletPath("/auth/google/exchange")
                                        .cookie(
                                                csrf.getResponse().getCookie("XSRF-TOKEN"),
                                                new Cookie("BREWSKILL_HANDOFF", raw))
                                        .header(
                                                data.path("headerName").asText(),
                                                data.path("token").asText())
                                        .contentType("application/json")
                                        .content("{}"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.data.onboardingStatus").value("NOT_SELECTED"))
                        .andExpect(jsonPath("$.data.accessToken").doesNotExist())
                        .andReturn();
        assertThat(exchange.getResponse().getHeader("Set-Cookie")).contains("Max-Age=0");
        User user =
                users.findById(users.findIdByGoogleSubject(subject).orElseThrow()).orElseThrow();
        assertThat(user.getRoles()).isEmpty();
        assertThat(user.getPasswordHash()).isNull();
        assertThatThrownBy(() -> completion.exchangeGoogle(raw))
                .isInstanceOf(AuthenticationFailure.class);
    }

    @Test
    void returningSubjectUsesSavedRolesEvenIfProviderEmailChanges() throws Exception {
        var first = completion.exchangeGoogle(handoff());
        onboarding.select(first.onboardingToken(), new RoleSelection(Set.of(Role.TRAINER)));
        Long id = users.findIdByGoogleSubject(subject).orElseThrow();
        email = "changed@example.test";
        var returning = completion.exchangeGoogle(handoff());
        assertThat(returning.user().userId()).isEqualTo(id);
        assertThat(returning.user().activeRoles()).containsExactly(Role.TRAINER);
        assertThat(users.count()).isEqualTo(1);
    }

    @Test
    void pendingManagerGoogleUserNeverReceivesBusinessToken() throws Exception {
        var first = completion.exchangeGoogle(handoff());
        onboarding.select(first.onboardingToken(), new RoleSelection(Set.of(Role.MANAGER)));
        var returning = completion.exchangeGoogle(handoff());
        assertThat(returning.onboardingStatus()).isEqualTo(OnboardingStatus.PENDING_APPROVAL);
        assertThat(returning.accessToken()).isNull();
    }

    @Test
    void unlinkedEmailCollisionNeverMergesOrGrantsExistingAccount() throws Exception {
        users.saveAndFlush(
                User.passwordUser(
                        "existing.user", email, "Existing", "preserved-hash", Set.of(Role.ADMIN)));
        var result = callback(false);
        assertThat(result.getResponse().getRedirectedUrl())
                .isEqualTo("http://localhost:8080/login?oauth_error=email_conflict");
        assertThat(users.findIdByGoogleSubject(subject)).isEmpty();
        assertThat(users.findByIdentifier("existing.user").orElseThrow().getPasswordHash())
                .isEqualTo("preserved-hash");
    }

    @Test
    void wrongStateNonceMissingIdentityAndUnverifiedEmailFailSafely() throws Exception {
        assertThat(callback(true).getResponse().getRedirectedUrl())
                .contains("oauth_error=provider_failed");
        assertThat(users.count()).isZero();
        badNonce = true;
        assertThat(callback(false).getResponse().getRedirectedUrl())
                .contains("oauth_error=provider_failed");
        assertThat(users.count()).isZero();
        badNonce = false;
        verified = false;
        assertThat(callback(false).getResponse().getRedirectedUrl())
                .contains("oauth_error=identity_failed");
        assertThat(users.count()).isZero();
        verified = true;
        subject = "";
        assertThat(callback(false).getResponse().getRedirectedUrl()).contains("oauth_error=");
        assertThat(users.count()).isZero();
    }

    @Test
    void providerDenialAndMissingHandoffOrCsrfCannotAuthenticate() throws Exception {
        mvc.perform(
                        get("/api/login/oauth2/code/google")
                                .contextPath("/api")
                                .servletPath("/login/oauth2/code/google")
                                .param("error", "access_denied"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(
                        post("/api/auth/google/exchange")
                                .contextPath("/api")
                                .servletPath("/auth/google/exchange")
                                .contentType("application/json")
                                .content("{}"))
                .andExpect(status().isForbidden());
        var result =
                new IdentityHttp(mvc, mapper).post("/auth/google/exchange", Map.of(), null, null);
        assertThat(result.getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void expiredHandoffAndAccountVersionChangesAreRejected() throws Exception {
        String raw = handoff();
        jdbc.update("UPDATE identity_contexts SET expires_at=now()-interval '1 second'");
        assertThatThrownBy(() -> completion.exchangeGoogle(raw))
                .isInstanceOf(AuthenticationFailure.class);
        String stale = handoff();
        User user =
                users.findById(users.findIdByGoogleSubject(subject).orElseThrow()).orElseThrow();
        user.changeStatus(AccountStatus.LOCKED);
        users.saveAndFlush(user);
        assertThatThrownBy(() -> completion.exchangeGoogle(stale))
                .isInstanceOf(AuthenticationFailure.class);
    }
}
