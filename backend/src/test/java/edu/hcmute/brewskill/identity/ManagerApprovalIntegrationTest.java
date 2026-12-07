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
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class ManagerApprovalIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UserRepository users;
    @Autowired ManagerRequestRepository requests;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder passwords;
    @Autowired RegistrationService registration;
    @Autowired AuthenticationService authentication;
    @Autowired OnboardingService onboarding;
    private IdentityHttp http;
    private String admin;
    private String pending;
    private Long requestId;
    private static String hash;

    @BeforeEach
    void setup() throws Exception {
        jdbc.update("DELETE FROM manager_role_requests");
        users.deleteAll();
        jdbc.update("DELETE FROM auth_request_limits");
        if (hash == null) hash = passwords.encode("old admin password");
        users.saveAndFlush(
                User.passwordUser(
                        "admin.user",
                        "admin@example.test",
                        "Admin User",
                        hash,
                        Set.of(Role.ADMIN)));
        admin =
                authentication
                        .login(new LoginRequest("admin.user", "old admin password"))
                        .accessToken();
        registration.register(
                new RegistrationRequest(
                        "Manager Candidate",
                        "candidate.user",
                        "candidate@example.test",
                        "abcdefgh"),
                "peer");
        String raw =
                authentication
                        .login(new LoginRequest("candidate.user", "abcdefgh"))
                        .onboardingToken();
        LoginResult result = onboarding.select(raw, new RoleSelection(Set.of(Role.MANAGER)));
        pending = result.onboardingToken();
        requestId = result.approval().id();
        http = new IdentityHttp(mvc, mapper);
    }

    @Test
    void pendingHasNoRolesOrBusinessAccessAndRepeatedLoginDoesNotDuplicateRequests()
            throws Exception {
        assertThat(users.findByIdentifier("candidate.user").orElseThrow().getRoles()).isEmpty();
        assertThat(onboarding.state(pending).onboardingStatus())
                .isEqualTo(OnboardingStatus.PENDING_APPROVAL);
        assertThat(
                        authentication
                                .login(new LoginRequest("candidate.user", "abcdefgh"))
                                .accessToken())
                .isNull();
        assertThat(requests.count()).isEqualTo(1);
        mvc.perform(
                        get("/api/auth/me")
                                .contextPath("/api")
                                .servletPath("/auth/me")
                                .header("X-Onboarding-Token", pending))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminListsApprovesAndNewSignInAloneGrantsManager() throws Exception {
        mvc.perform(
                        get("/api/auth/manager-requests")
                                .contextPath("/api")
                                .servletPath("/auth/manager-requests")
                                .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("PENDING"));
        var result =
                http.post(
                        "/auth/manager-requests/" + requestId + "/approve",
                        Map.of("reason", "Approved business request"),
                        admin,
                        null);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(http.data(result).path("reviewerId").asLong()).isPositive();
        assertThatThrownBy(() -> onboarding.state(pending))
                .isInstanceOf(AuthenticationFailure.class);
        var login = authentication.login(new LoginRequest("candidate.user", "abcdefgh"));
        assertThat(login.user().activeRoles()).containsExactly(Role.MANAGER);
        assertThat(login.onboardingToken()).isNull();
        assertThat(
                        http.post(
                                        "/auth/manager-requests/" + requestId + "/approve",
                                        Map.of("reason", "Approved business request"),
                                        admin,
                                        null)
                                .getResponse()
                                .getStatus())
                .isEqualTo(409);
    }

    @Test
    void rejectionPreservesAuditAndRequiresFreshOnboardingChallenge() throws Exception {
        assertThat(
                        http.post(
                                        "/auth/manager-requests/" + requestId + "/reject",
                                        Map.of("reason", "Select training roles first."),
                                        admin,
                                        null)
                                .getResponse()
                                .getStatus())
                .isEqualTo(200);
        assertThatThrownBy(
                        () -> onboarding.select(pending, new RoleSelection(Set.of(Role.TRAINER))))
                .isInstanceOf(AuthenticationFailure.class);
        var fresh = authentication.login(new LoginRequest("candidate.user", "abcdefgh"));
        assertThat(fresh.onboardingStatus()).isEqualTo(OnboardingStatus.NOT_SELECTED);
        assertThat(fresh.approval().status()).isEqualTo("REJECTED");
        assertThat(
                        onboarding
                                .select(
                                        fresh.onboardingToken(),
                                        new RoleSelection(Set.of(Role.TRAINER)))
                                .user()
                                .activeRoles())
                .containsExactly(Role.TRAINER);
        assertThat(requests.findById(requestId).orElseThrow().getStatus()).isEqualTo("REJECTED");
    }

    @Test
    void onlyAdminCanReviewAndRoleInjectionCannotSelfApprove() throws Exception {
        users.saveAndFlush(
                User.passwordUser(
                        "trainer.user",
                        "trainer@example.test",
                        "Trainer User",
                        hash,
                        Set.of(Role.TRAINER)));
        String trainer =
                authentication
                        .login(new LoginRequest("trainer.user", "old admin password"))
                        .accessToken();
        for (String action : List.of("approve", "reject")) {
            assertThat(
                            http.post(
                                            "/auth/manager-requests/" + requestId + "/" + action,
                                            Map.of(),
                                            trainer,
                                            null)
                                    .getResponse()
                                    .getStatus())
                    .isEqualTo(403);
            assertThat(
                            http.post(
                                            "/auth/manager-requests/" + requestId + "/" + action,
                                            Map.of(),
                                            null,
                                            pending)
                                    .getResponse()
                                    .getStatus())
                    .isIn(401, 403);
        }
        assertThat(users.findByIdentifier("candidate.user").orElseThrow().getRoles()).isEmpty();
    }

    @Test
    void concurrentOppositeAdminDecisionsHaveOneWinner() throws Exception {
        var pool = Executors.newFixedThreadPool(2);
        try {
            var gate = new CountDownLatch(1);
            List<Future<Integer>> calls = new ArrayList<>();
            for (String action : List.of("approve", "reject"))
                calls.add(
                        pool.submit(
                                () -> {
                                    gate.await();
                                    return http.post(
                                                    "/auth/manager-requests/"
                                                            + requestId
                                                            + "/"
                                                            + action,
                                                    Map.of("reason", "Business decision"),
                                                    admin,
                                                    null)
                                            .getResponse()
                                            .getStatus();
                                }));
            gate.countDown();
            assertThat(
                            List.of(
                                    calls.get(0).get(30, TimeUnit.SECONDS),
                                    calls.get(1).get(30, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200, 409);
        } finally {
            pool.shutdownNow();
        }
        var request = requests.findById(requestId).orElseThrow();
        assertThat(request.getReviewerId()).isNotNull();
        assertThat(request.getReviewedAt()).isNotNull();
    }

    @Test
    void lockedAccountCannotBeApprovedAndAdminDoesNotInheritManager() throws Exception {
        User candidate = users.findByIdentifier("candidate.user").orElseThrow();
        candidate.changeStatus(AccountStatus.LOCKED);
        users.saveAndFlush(candidate);
        assertThat(
                        http.post(
                                        "/auth/manager-requests/" + requestId + "/approve",
                                        Map.of("reason", "Approved business request"),
                                        admin,
                                        null)
                                .getResponse()
                                .getStatus())
                .isEqualTo(409);
        assertThat(
                        authentication
                                .login(new LoginRequest("admin.user", "old admin password"))
                                .user()
                                .activeRoles())
                .containsExactly(Role.ADMIN);
    }

    @Test
    void decisionReasonsAreMandatoryAndProcessedHistoryIsRecordedWithoutReplayingReview()
            throws Exception {
        assertThat(
                        http.post(
                                        "/auth/manager-requests/" + requestId + "/approve",
                                        Map.of(),
                                        admin,
                                        null)
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
        assertThat(
                        http.post(
                                        "/auth/manager-requests/" + requestId + "/approve",
                                        Map.of("reason", "Business approval"),
                                        admin,
                                        null)
                                .getResponse()
                                .getStatus())
                .isEqualTo(200);
        mvc.perform(
                        get("/api/auth/manager-requests")
                                .contextPath("/api")
                                .servletPath("/auth/manager-requests")
                                .param("status", "APPROVED")
                                .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].reason").value("Business approval"))
                .andExpect(jsonPath("$.data[0].reviewerId").isNumber())
                .andExpect(jsonPath("$.data[0].reviewedAt").isString());
        assertThat(
                        jdbc.queryForObject(
                                "select count(*) from administrative_audit_log where action='APPROVE_MANAGER' and target_id=(select user_id from manager_role_requests where id=?)",
                                Long.class,
                                requestId))
                .isEqualTo(1);
        assertThat(
                        http.post(
                                        "/auth/manager-requests/" + requestId + "/reject",
                                        Map.of("reason", "Repeated decision"),
                                        admin,
                                        null)
                                .getResponse()
                                .getStatus())
                .isEqualTo(409);
    }
}
