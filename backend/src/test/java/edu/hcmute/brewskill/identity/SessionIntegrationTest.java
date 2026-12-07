package edu.hcmute.brewskill.identity;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.hcmute.brewskill.identity.controller.SessionCookies;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.service.*;
import jakarta.servlet.http.Cookie;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class SessionIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired AuthenticationService authentication;
    @Autowired SessionService sessions;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder passwords;
    @Autowired JdbcTemplate jdbc;
    private static String hash;
    private User user;

    @BeforeEach
    void setup() {
        jdbc.update("DELETE FROM manager_role_requests");
        users.deleteAll();
        jdbc.update("DELETE FROM auth_request_limits");
        if (hash == null) hash = passwords.encode("Session-test-password");
        user =
                users.saveAndFlush(
                        User.passwordUser(
                                "session.user",
                                "session@example.test",
                                "Session User",
                                hash,
                                Set.of(Role.BARISTA)));
    }

    private LoginResult login(boolean remember) {
        return authentication.login(
                new LoginRequest("session.user", "Session-test-password", remember));
    }

    private int me(String token) throws Exception {
        return mvc.perform(
                        get("/api/auth/me")
                                .contextPath("/api")
                                .servletPath("/auth/me")
                                .header("Authorization", "Bearer " + token))
                .andReturn()
                .getResponse()
                .getStatus();
    }

    private MvcResult credentialPost(String path, Object body, String cookie) throws Exception {
        var csrf =
                mvc.perform(get("/api/auth/csrf").contextPath("/api").servletPath("/auth/csrf"))
                        .andReturn();
        var data = mapper.readTree(csrf.getResponse().getContentAsString()).path("data");
        var request =
                post("/api" + path)
                        .contextPath("/api")
                        .servletPath(path)
                        .cookie(csrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header(data.path("headerName").asText(), data.path("token").asText())
                        .contentType("application/json")
                        .content(mapper.writeValueAsString(body));
        if (cookie != null) request.cookie(new Cookie(SessionCookies.NAME, cookie));
        return mvc.perform(request).andReturn();
    }

    @Test
    void cookiePoliciesDistinguishNormalAndRememberedSessionsAndHideRefreshFromJson()
            throws Exception {
        for (boolean remember : List.of(false, true)) {
            var result =
                    credentialPost(
                            "/auth/login",
                            Map.of(
                                    "identifier",
                                    "session.user",
                                    "password",
                                    "Session-test-password",
                                    "rememberMe",
                                    remember),
                            null);
            assertThat(result.getResponse().getStatus()).isEqualTo(200);
            var cookie = result.getResponse().getCookie(SessionCookies.NAME);
            assertThat(cookie).isNotNull();
            assertThat(cookie.isHttpOnly()).isTrue();
            assertThat(cookie.getSecure()).isFalse();
            assertThat(cookie.getPath()).isEqualTo("/api/auth");
            assertThat(cookie.getAttribute("SameSite")).isEqualTo("Lax");
            if (remember) assertThat(cookie.getMaxAge()).isBetween(2591990, 2592000);
            else assertThat(cookie.getMaxAge()).isEqualTo(-1);
            assertThat(result.getResponse().getContentAsString())
                    .doesNotContain(
                            cookie.getValue(), "refresh", "sessionId", "authenticatedVersion");
        }
    }

    @Test
    void refreshRotatesHashedTokensAndReplayCommitsFamilyRevocation() throws Exception {
        var original = login(false);
        var next = sessions.refresh(original.refresh().raw());
        assertThat(next.refresh().raw()).isNotEqualTo(original.refresh().raw());
        assertThat(
                        jdbc.queryForList(
                                "SELECT token_hash FROM identity_refresh_tokens", String.class))
                .doesNotContain(original.refresh().raw(), next.refresh().raw());
        assertThat(me(next.accessToken())).isEqualTo(200);
        assertThatThrownBy(() -> sessions.refresh(original.refresh().raw()))
                .isInstanceOf(AuthenticationFailure.class);
        assertThat(me(original.accessToken())).isEqualTo(401);
        assertThat(me(next.accessToken())).isEqualTo(401);
        assertThatThrownBy(() -> sessions.refresh(next.refresh().raw()))
                .isInstanceOf(AuthenticationFailure.class);
        assertThat(
                        jdbc.queryForObject(
                                "SELECT count(*) FROM identity_refresh_sessions WHERE revoked_at IS NOT NULL",
                                Integer.class))
                .isEqualTo(1);
    }

    @Test
    void logoutRevokesOnlyCurrentFamilyIncludingItsAccessToken() throws Exception {
        var first = login(false);
        var second = login(true);
        var result = credentialPost("/auth/logout", Map.of(), first.refresh().raw());
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(result.getResponse().getCookie(SessionCookies.NAME).getMaxAge()).isZero();
        assertThat(me(first.accessToken())).isEqualTo(401);
        assertThat(me(second.accessToken())).isEqualTo(200);
        assertThatThrownBy(() -> sessions.refresh(first.refresh().raw()))
                .isInstanceOf(AuthenticationFailure.class);
    }

    @Test
    void absentInvalidExpiredAndRevokedRefreshAreRejected() throws Exception {
        for (String raw : Arrays.asList(null, "invalid", "z".repeat(43)))
            assertThat(credentialPost("/auth/refresh", Map.of(), raw).getResponse().getStatus())
                    .isEqualTo(401);
        var original = login(false);
        jdbc.update(
                "UPDATE identity_refresh_sessions SET created_at=now()-interval '2 days',expires_at=now()-interval '1 day'");
        assertThatThrownBy(() -> sessions.refresh(original.refresh().raw()))
                .isInstanceOf(AuthenticationFailure.class);
        assertThat(me(original.accessToken())).isEqualTo(401);
    }

    @Test
    void cookieEndpointsRequireRealCsrfEvenWithValidBearer() throws Exception {
        var original = login(false);
        for (String path : List.of("/auth/refresh", "/auth/logout"))
            assertThat(
                            mvc.perform(
                                            post("/api" + path)
                                                    .contextPath("/api")
                                                    .servletPath(path)
                                                    .cookie(
                                                            new Cookie(
                                                                    SessionCookies.NAME,
                                                                    original.refresh().raw()))
                                                    .header(
                                                            "Authorization",
                                                            "Bearer " + original.accessToken()))
                                    .andReturn()
                                    .getResponse()
                                    .getStatus())
                    .isEqualTo(403);
        assertThat(me(original.accessToken())).isEqualTo(200);
    }

    @Test
    void concurrentRotationAllowsOneWinnerAndReplayInvalidatesTheFamily() throws Exception {
        var original = login(false);
        var gate = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);
        try {
            Callable<LoginResult> rotate =
                    () -> {
                        gate.await();
                        try {
                            return sessions.refresh(original.refresh().raw());
                        } catch (AuthenticationFailure error) {
                            return null;
                        }
                    };
            var first = pool.submit(rotate);
            var second = pool.submit(rotate);
            gate.countDown();
            var results =
                    Arrays.asList(
                            first.get(20, TimeUnit.SECONDS), second.get(20, TimeUnit.SECONDS));
            assertThat(results.stream().filter(Objects::nonNull).count()).isEqualTo(1);
            assertThat(
                            me(
                                    results.stream()
                                            .filter(Objects::nonNull)
                                            .findFirst()
                                            .orElseThrow()
                                            .accessToken()))
                    .isEqualTo(401);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void accountLockAndRoleChangeInvalidateRefreshEvenAfterUnlock() throws Exception {
        var original = login(false);
        user.changeStatus(AccountStatus.LOCKED);
        user = users.saveAndFlush(user);
        assertThatThrownBy(() -> sessions.refresh(original.refresh().raw()))
                .isInstanceOf(AuthenticationFailure.class);
        user.changeStatus(AccountStatus.ACTIVE);
        user.replaceRoles(Set.of(Role.TRAINER));
        users.saveAndFlush(user);
        assertThatThrownBy(() -> sessions.refresh(original.refresh().raw()))
                .isInstanceOf(AuthenticationFailure.class);
        assertThat(me(original.accessToken())).isEqualTo(401);
    }

    @Test
    void profileMutationKeepsCurrentCookieUsableAndPasswordChangeRevokesAllFamilies()
            throws Exception {
        var original = login(false);
        var another = login(true);
        var update =
                mvc.perform(
                                patch("/api/auth/me")
                                        .contextPath("/api")
                                        .servletPath("/auth/me")
                                        .header("Authorization", "Bearer " + original.accessToken())
                                        .contentType("application/json")
                                        .content("{\"fullName\":\"Updated\"}"))
                        .andReturn();
        assertThat(update.getResponse().getStatus()).isEqualTo(200);
        var next = sessions.refresh(original.refresh().raw());
        assertThat(me(next.accessToken())).isEqualTo(200);
        assertThatThrownBy(() -> sessions.refresh(another.refresh().raw()))
                .isInstanceOf(AuthenticationFailure.class);
        var changed =
                mvc.perform(
                                post("/api/auth/me/password")
                                        .contextPath("/api")
                                        .servletPath("/auth/me/password")
                                        .header("Authorization", "Bearer " + next.accessToken())
                                        .contentType("application/json")
                                        .content(
                                                "{\"currentPassword\":\"Session-test-password\",\"newPassword\":\"Replacement-password\"}"))
                        .andReturn();
        assertThat(changed.getResponse().getStatus()).isEqualTo(200);
        assertThatThrownBy(() -> sessions.refresh(next.refresh().raw()))
                .isInstanceOf(AuthenticationFailure.class);
        assertThat(me(next.accessToken())).isEqualTo(401);
    }
}
