package edu.hcmute.brewskill.identity;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.*;
import edu.hcmute.brewskill.identity.dao.*;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.service.*;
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
class RegistrationIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder passwords;
    @Autowired JdbcTemplate jdbc;
    @Autowired RegistrationService registration;
    @Autowired OnboardingService onboarding;
    private static final String PASSWORD = "abcdefgh";

    @BeforeEach
    void clean() {
        jdbc.update("DELETE FROM manager_role_requests");
        users.deleteAll();
        jdbc.update("DELETE FROM auth_request_limits");
    }

    RegistrationRequest input() {
        return new RegistrationRequest(" New User ", " New.User ", " NEW@example.test ", PASSWORD);
    }

    MvcResult postJson(String path, Object body, String header, String value) throws Exception {
        var csrf =
                mvc.perform(get("/api/auth/csrf").contextPath("/api").servletPath("/auth/csrf"))
                        .andReturn();
        var details = mapper.readTree(csrf.getResponse().getContentAsString()).path("data");
        var request =
                post("/api" + path)
                        .contextPath("/api")
                        .servletPath(path)
                        .cookie(csrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header(details.path("headerName").asText(), details.path("token").asText())
                        .contentType("application/json")
                        .content(mapper.writeValueAsString(body));
        if (header != null) request.header(header, value);
        return mvc.perform(request).andReturn();
    }

    JsonNode data(MvcResult r) throws Exception {
        return mapper.readTree(r.getResponse().getContentAsString()).path("data");
    }

    String challenge() throws Exception {
        var result =
                postJson(
                        "/auth/login",
                        Map.of("identifier", "new.user", "password", PASSWORD),
                        null,
                        null);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(data(result).path("accessToken").isMissingNode()).isTrue();
        return data(result).path("onboardingToken").asText();
    }

    @Test
    void registrationCreatesRoleFreeIdentityAndImmediateRestrictedSignInWithoutMail()
            throws Exception {
        var response = postJson("/auth/register", input(), null, null);
        assertThat(response.getResponse().getStatus()).isEqualTo(201);
        assertThat(response.getResponse().getContentAsString())
                .doesNotContain("token", "email before", "verification");
        User u = users.findByIdentifier("new.user").orElseThrow();
        assertThat(u.getRoles()).isEmpty();
        assertThat(u.getDefaultActiveRoles()).isEmpty();
        assertThat(u.getStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(u.getOnboardingStatus()).isEqualTo(OnboardingStatus.NOT_SELECTED);
        assertThat(passwords.matches(PASSWORD, u.getPasswordHash())).isTrue();
        String raw = challenge();
        assertThat(raw).hasSize(43);
        assertThat(jdbc.queryForObject("SELECT token_hash FROM identity_contexts", String.class))
                .doesNotContain(raw);
        mvc.perform(
                        get("/api/auth/me")
                                .contextPath("/api")
                                .servletPath("/auth/me")
                                .header("Authorization", "Bearer " + raw))
                .andExpect(status().isUnauthorized());
        for (String path : List.of("/auth/email/verify", "/auth/email/resend-verification"))
            assertThat(postJson(path, Map.of("token", raw), null, null).getResponse().getStatus())
                    .isIn(401, 403);
    }

    @Test
    void validatesRequiredFieldsPolicyAndRejectsPrivilegeInjection() throws Exception {
        for (var payload :
                List.of(
                        Map.of(),
                        Map.of(
                                "fullName",
                                "New",
                                "username",
                                "a",
                                "email",
                                "invalid",
                                "password",
                                PASSWORD),
                        Map.of(
                                "fullName",
                                "New",
                                "username",
                                "new.user",
                                "email",
                                "new@example.test",
                                "password",
                                "abc 12345"),
                        Map.of(
                                "fullName",
                                "New",
                                "username",
                                "new.user",
                                "email",
                                "new@example.test",
                                "password",
                                PASSWORD,
                                "roles",
                                List.of("ADMIN"))))
            assertThat(postJson("/auth/register", payload, null, null).getResponse().getStatus())
                    .isEqualTo(400);
        mvc.perform(
                        post("/api/auth/register")
                                .contextPath("/api")
                                .servletPath("/auth/register")
                                .contentType("application/json")
                                .content("{}"))
                .andExpect(status().isForbidden());
        assertThat(users.count()).isZero();
    }

    @Test
    void handlesDuplicateUsernameAndEmailAndConcurrentCreation() throws Exception {
        var pool = Executors.newFixedThreadPool(2);
        try {
            var start = new CountDownLatch(1);
            List<Future<Integer>> calls = new ArrayList<>();
            for (int i = 0; i < 2; i++)
                calls.add(
                        pool.submit(
                                () -> {
                                    start.await();
                                    try {
                                        registration.register(
                                                input(), UUID.randomUUID().toString());
                                        return 201;
                                    } catch (AuthenticationFailure e) {
                                        return e.status();
                                    }
                                }));
            start.countDown();
            assertThat(
                            List.of(
                                    calls.get(0).get(30, TimeUnit.SECONDS),
                                    calls.get(1).get(30, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(201, 409);
        } finally {
            pool.shutdownNow();
        }
        for (var request :
                List.of(
                        input(),
                        new RegistrationRequest(
                                "Other", "other.user", "new@example.test", PASSWORD),
                        new RegistrationRequest(
                                "Other", "new.user", "other@example.test", PASSWORD)))
            assertThat(postJson("/auth/register", request, null, null).getResponse().getStatus())
                    .isEqualTo(409);
        assertThat(users.count()).isEqualTo(1);
    }

    @Test
    void durableRegistrationBudgetSurvivesFailureAndExpires() {
        jdbc.update(
                "INSERT INTO auth_request_limits VALUES (?,30,now()+interval '1 minute')",
                edu.hcmute.brewskill.identity.security.OpaqueTokens.hash("register:test-peer"));
        assertThatThrownBy(() -> registration.register(input(), "test-peer"))
                .isInstanceOf(RateLimitFailure.class);
        jdbc.update("UPDATE auth_request_limits SET expires_at=now()-interval '1 second'");
        registration.register(input(), "test-peer");
        assertThat(users.count()).isEqualTo(1);
    }

    @Test
    void roleChoicesPersistAndSubsequentLoginSkipsOnboarding() throws Exception {
        for (Set<Role> roles : List.of(Set.of(Role.BARISTA), Set.of(Role.TRAINER))) {
            users.deleteAll();
            registration.register(input(), UUID.randomUUID().toString());
            var selected = onboarding.select(challenge(), new RoleSelection(roles));
            assertThat(selected.accessToken()).isNotBlank();
            assertThat(selected.user().activeRoles()).isEqualTo(roles);
            var again =
                    postJson(
                            "/auth/login",
                            Map.of("identifier", "new.user", "password", PASSWORD),
                            null,
                            null);
            assertThat(data(again).path("accessToken").asText()).isNotBlank();
            assertThat(data(again).path("onboardingToken").isMissingNode()).isTrue();
            User u = users.findByIdentifier("new.user").orElseThrow();
            assertThat(u.getDefaultActiveRoles()).isEqualTo(roles);
        }
    }

    @Test
    void forbiddenChoicesForgedExpiredReplayedAndSupersededChallengesFail() throws Exception {
        registration.register(input(), "peer");
        String first = challenge();
        String raw = challenge();
        assertThatThrownBy(() -> onboarding.state(first)).isInstanceOf(AuthenticationFailure.class);
        for (Set<Role> roles :
                List.of(
                        Set.of(Role.ADMIN),
                        Set.of(Role.BARISTA, Role.TRAINER),
                        Set.of(Role.ADMIN, Role.BARISTA),
                        Set.of(Role.MANAGER, Role.BARISTA),
                        Set.of(Role.MANAGER, Role.TRAINER),
                        Set.<Role>of()))
            assertThat(
                            postJson(
                                            "/auth/onboarding/roles",
                                            new RoleSelection(roles),
                                            "X-Onboarding-Token",
                                            raw)
                                    .getResponse()
                                    .getStatus())
                    .isEqualTo(400);
        assertThatThrownBy(() -> onboarding.state("A".repeat(43)))
                .isInstanceOf(AuthenticationFailure.class);
        jdbc.update("UPDATE identity_contexts SET expires_at=now()-interval '1 second'");
        assertThatThrownBy(() -> onboarding.state(raw)).isInstanceOf(AuthenticationFailure.class);
        String fresh = challenge();
        onboarding.select(fresh, new RoleSelection(Set.of(Role.BARISTA)));
        assertThatThrownBy(() -> onboarding.select(fresh, new RoleSelection(Set.of(Role.TRAINER))))
                .isInstanceOf(AuthenticationFailure.class);
    }

    @Test
    void concurrentOnboardingAllowsExactlyOneDecision() throws Exception {
        registration.register(input(), "peer");
        String raw = challenge();
        var pool = Executors.newFixedThreadPool(2);
        try {
            var gate = new CountDownLatch(1);
            List<Future<Integer>> calls = new ArrayList<>();
            for (Role role : List.of(Role.BARISTA, Role.TRAINER))
                calls.add(
                        pool.submit(
                                () -> {
                                    gate.await();
                                    try {
                                        onboarding.select(raw, new RoleSelection(Set.of(role)));
                                        return 200;
                                    } catch (AuthenticationFailure e) {
                                        return e.status();
                                    }
                                }));
            gate.countDown();
            assertThat(
                            List.of(
                                    calls.get(0).get(30, TimeUnit.SECONDS),
                                    calls.get(1).get(30, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200, 401);
        } finally {
            pool.shutdownNow();
        }
        assertThat(users.findByIdentifier("new.user").orElseThrow().getRoles()).hasSize(1);
    }

    @Test
    void lockedAndInactiveRoleFreeAccountsStayBlocked() throws Exception {
        registration.register(input(), "peer");
        String raw = challenge();
        User user = users.findByIdentifier("new.user").orElseThrow();
        for (AccountStatus status : List.of(AccountStatus.LOCKED, AccountStatus.INACTIVE)) {
            user.changeStatus(status);
            user = users.saveAndFlush(user);
            assertThat(
                            postJson(
                                            "/auth/login",
                                            Map.of("identifier", "new.user", "password", PASSWORD),
                                            null,
                                            null)
                                    .getResponse()
                                    .getStatus())
                    .isEqualTo(403);
            assertThatThrownBy(() -> onboarding.state(raw))
                    .isInstanceOf(AuthenticationFailure.class);
        }
    }

    @Test
    void optionalEmailIsNullAndDoesNotConflictAcrossUsernameOnlyAccounts() throws Exception {
        for (int i = 0; i < 3; i++) {
            var body = new java.util.HashMap<String, Object>();
            body.put("fullName", "No Email");
            body.put("username", "no.email" + i);
            body.put("password", PASSWORD);
            if (i == 1) body.put("email", null);
            if (i == 2) body.put("email", "   ");
            assertThat(postJson("/auth/register", body, null, null).getResponse().getStatus())
                    .isEqualTo(201);
            User account = users.findByIdentifier("no.email" + i).orElseThrow();
            assertThat(account.getEmail()).isNull();
            var login =
                    postJson(
                            "/auth/login",
                            Map.of("identifier", "no.email" + i, "password", PASSWORD),
                            null,
                            null);
            assertThat(login.getResponse().getStatus()).isEqualTo(200);
            assertThat(data(login).path("onboardingStatus").asText()).isEqualTo("NOT_SELECTED");
        }
    }
}
