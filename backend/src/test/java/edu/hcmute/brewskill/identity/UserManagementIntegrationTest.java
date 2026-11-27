package edu.hcmute.brewskill.identity;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.*;
import edu.hcmute.brewskill.identity.dao.*;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.mapper.IdentityMapper;
import edu.hcmute.brewskill.identity.service.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.*;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class UserManagementIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UserRepository users;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder passwords;
    @Autowired AuthenticationService authentication;
    @Autowired RegistrationService registration;
    @Autowired OnboardingService onboarding;
    @Autowired UserManagementService management;
    @Autowired PlatformTransactionManager transactions;
    @Autowired jakarta.persistence.EntityManagerFactory entityManagerFactory;
    private IdentityHttp http;
    private String admin;
    private Long adminId;
    private Long targetId;
    private static String hash;

    @Test
    void directoryRoleLoadingStaysBoundedByPageRatherThanUserCount() throws Exception {
        for (int i = 0; i < 20; i++)
            account("paged.user" + i, "Paged User " + i, Role.TRAINER, AccountStatus.ACTIVE);
        var stats = entityManagerFactory.unwrap(org.hibernate.SessionFactory.class).getStatistics();
        stats.setStatisticsEnabled(true);
        try {
            stats.clear();
            assertThat(directory("size=10").path("items")).hasSize(10);
            assertThat(stats.getPrepareStatementCount()).isLessThanOrEqualTo(5);
        } finally {
            stats.setStatisticsEnabled(false);
        }
    }

    @Test
    void actorLockContentionRollsBackWithoutWaitingForApprovalLockOrder() throws Exception {
        registration.register(
                new RegistrationRequest("Older Candidate", "older.candidate", null, "abcdefgh"),
                "peer");
        LoginResult pending =
                onboarding.select(
                        authentication
                                .login(new LoginRequest("older.candidate", "abcdefgh"))
                                .onboardingToken(),
                        new RoleSelection(Set.of(Role.MANAGER)));
        User candidate = users.findByUsername("older.candidate").orElseThrow();
        Long lateAdminId =
                account("late.admin", "Later Admin", Role.ADMIN, AccountStatus.ACTIVE).getId();
        String lateAdmin = token("late.admin");
        var held = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var pool = Executors.newSingleThreadExecutor();
        try {
            var holder =
                    pool.submit(
                            () ->
                                    new TransactionTemplate(transactions)
                                            .executeWithoutResult(
                                                    state -> {
                                                        jdbc.queryForObject(
                                                                "select id from users where id=? for update",
                                                                Long.class,
                                                                lateAdminId);
                                                        held.countDown();
                                                        try {
                                                            if (!release.await(
                                                                    20, TimeUnit.SECONDS))
                                                                throw new IllegalStateException(
                                                                        "Test lock was not released.");
                                                        } catch (InterruptedException error) {
                                                            Thread.currentThread().interrupt();
                                                            throw new IllegalStateException(error);
                                                        }
                                                    }));
            assertThat(held.await(10, TimeUnit.SECONDS)).isTrue();
            var conflict =
                    action(
                            candidate.getId(),
                            "lock",
                            candidate.getAuthorizationVersion(),
                            lateAdmin);
            assertThat(conflict.getResponse().getStatus()).isEqualTo(409);
            assertThat(
                            mapper.readTree(conflict.getResponse().getContentAsString())
                                    .path("code")
                                    .asText())
                    .isEqualTo("ACCOUNT_CONFLICT");
            release.countDown();
            holder.get(10, TimeUnit.SECONDS);
            assertThat(users.findById(candidate.getId()).orElseThrow().getStatus())
                    .isEqualTo(AccountStatus.ACTIVE);
            assertThat(
                            http.post(
                                            "/auth/manager-requests/"
                                                    + pending.approval().id()
                                                    + "/approve",
                                            Map.of(),
                                            lateAdmin,
                                            null)
                                    .getResponse()
                                    .getStatus())
                    .isEqualTo(200);
        } finally {
            release.countDown();
            pool.shutdownNow();
        }
    }

    @BeforeEach
    void setup() {
        jdbc.update("DELETE FROM manager_role_requests");
        users.deleteAll();
        jdbc.update("DELETE FROM auth_request_limits");
        if (hash == null) hash = passwords.encode("abcdefgh");
        adminId = account("admin.user", "Administrator", Role.ADMIN, AccountStatus.ACTIVE).getId();
        targetId = account("barista.user", "Nguyen An", Role.BARISTA, AccountStatus.ACTIVE).getId();
        admin = token("admin.user");
        http = new IdentityHttp(mvc, mapper);
    }

    private User account(String username, String name, Role role, AccountStatus status) {
        User user =
                User.passwordUser(username, username + "@example.test", name, hash, Set.of(role));
        user.changeStatus(status);
        return users.saveAndFlush(user);
    }

    private String token(String username) {
        return authentication.login(new LoginRequest(username, "abcdefgh")).accessToken();
    }

    private MvcResult getApi(String path, String bearer) throws Exception {
        int split = path.indexOf('?');
        String servlet = split < 0 ? path : path.substring(0, split);
        var input =
                get(java.net.URI.create("/api" + path)).contextPath("/api").servletPath(servlet);
        if (bearer != null) input.header("Authorization", "Bearer " + bearer);
        return mvc.perform(input).andReturn();
    }

    private JsonNode directory(String query) throws Exception {
        var result = getApi("/users?" + query, admin);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        return http.data(result);
    }

    @Test
    void directoryUsesStablePagesAndActualGlobalStatusCountsIncludingOnboarding() throws Exception {
        account("trainer.user", "Trainer", Role.TRAINER, AccountStatus.LOCKED);
        account("inactive.user", "Inactive", Role.MANAGER, AccountStatus.INACTIVE);
        registration.register(
                new RegistrationRequest("New Account", "new.user", null, "abcdefgh"), "peer");
        var first = directory("size=2");
        assertThat(first.path("totalElements").asInt()).isEqualTo(5);
        assertThat(first.path("totalPages").asInt()).isEqualTo(3);
        assertThat(first.path("items").get(0).path("id").asLong()).isEqualTo(adminId);
        assertThat(first.path("items").get(1).path("id").asLong()).isEqualTo(targetId);
        assertThat(directory("size=2&page=2").path("items").get(0).path("role").isNull()).isTrue();
        assertThat(directory("size=2&page=5").path("items")).isEmpty();
        var counts = http.data(getApi("/users/statistics", admin));
        assertThat(counts.path("totalUsers").asInt()).isEqualTo(5);
        assertThat(counts.path("activeUsers").asInt()).isEqualTo(3);
        assertThat(counts.path("lockedUsers").asInt()).isEqualTo(1);
    }

    @Test
    void searchAndFiltersCombineAndTreatWildcardsLiterally() throws Exception {
        account("special.user", "An 100%_! Coffee", Role.TRAINER, AccountStatus.LOCKED);
        assertThat(directory("search=NGUYEN").path("totalElements").asInt()).isEqualTo(1);
        assertThat(directory("search=barista.user").path("totalElements").asInt()).isEqualTo(1);
        assertThat(directory("search=barista.user@example.test").path("totalElements").asInt())
                .isEqualTo(1);
        assertThat(directory("search=An&role=TRAINER&status=LOCKED").path("totalElements").asInt())
                .isEqualTo(1);
        assertThat(directory("search=An&role=BARISTA&status=LOCKED").path("items")).isEmpty();
        for (String query : List.of("%25", "_", "!"))
            assertThat(directory("search=" + query).path("totalElements").asInt()).isEqualTo(1);
        assertThat(directory("search=missing").path("items")).isEmpty();
    }

    @Test
    void malformedDirectoryQueriesReturnValidationErrors() throws Exception {
        for (String query :
                List.of(
                        "page=-1",
                        "page=abc",
                        "page=2147483647",
                        "size=0",
                        "size=101",
                        "role=OWNER",
                        "status=PENDING",
                        "search=" + "x".repeat(255))) {
            var result = getApi("/users?" + query, admin);
            assertThat(result.getResponse().getStatus()).as(query).isEqualTo(400);
            assertThat(
                            mapper.readTree(result.getResponse().getContentAsString())
                                    .path("code")
                                    .asText())
                    .isEqualTo("VALIDATION_ERROR");
        }
    }

    @Test
    void directoryReadsDenyAllNonAdminsAndAnonymousAndKeepBusinessApisDenied() throws Exception {
        for (Role role : List.of(Role.BARISTA, Role.TRAINER, Role.MANAGER)) {
            String username = "denied." + role.name().toLowerCase(Locale.ROOT);
            account(username, "Denied", role, AccountStatus.ACTIVE);
            for (String path : List.of("/users", "/users/statistics", "/users/" + targetId))
                assertThat(getApi(path, token(username)).getResponse().getStatus()).isEqualTo(403);
        }
        for (String path : List.of("/users", "/users/statistics", "/users/" + targetId))
            assertThat(getApi(path, null).getResponse().getStatus()).isEqualTo(401);
        assertThat(getApi("/competency/groups", admin).getResponse().getStatus()).isEqualTo(403);
    }

    @Test
    void detailsExposeOnlyAllowedFieldsAndSupportNullableLegacyInformation() throws Exception {
        jdbc.update("UPDATE users SET created_at=null,email=null WHERE id=?", targetId);
        var result = getApi("/users/" + targetId, admin);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        var data = http.data(result);
        List<String> fields = new ArrayList<>();
        data.fieldNames().forEachRemaining(fields::add);
        assertThat(fields)
                .containsExactlyInAnyOrder(
                        "id",
                        "fullName",
                        "username",
                        "email",
                        "role",
                        "status",
                        "onboardingStatus",
                        "createdAt",
                        "version");
        assertThat(data.path("email").isNull()).isTrue();
        assertThat(data.path("createdAt").isNull()).isTrue();
        assertThat(data.path("role").asText()).isEqualTo("BARISTA");
        for (String id : List.of("0", "-1", "abc", "9223372036854775808"))
            assertThat(getApi("/users/" + id, admin).getResponse().getStatus()).isEqualTo(400);
        assertThat(getApi("/users/9223372036854775807", admin).getResponse().getStatus())
                .isEqualTo(404);
    }

    private MvcResult action(Long id, String action, long version, String bearer) throws Exception {
        if (bearer == null) {
            String path = "/users/" + id + "/" + action;
            return mvc.perform(
                            post("/api" + path)
                                    .contextPath("/api")
                                    .servletPath(path)
                                    .with(
                                            org.springframework.security.test.web.servlet.request
                                                    .SecurityMockMvcRequestPostProcessors.csrf())
                                    .contentType("application/json")
                                    .content(mapper.writeValueAsString(Map.of("version", version))))
                    .andReturn();
        }
        return http.post("/users/" + id + "/" + action, Map.of("version", version), bearer, null);
    }

    @Test
    void lockUnlockPersistsAndOldBearerRemainsRevokedAfterUnlock() throws Exception {
        String oldToken = token("barista.user");
        assertThat(getApi("/auth/me", oldToken).getResponse().getStatus()).isEqualTo(200);
        var locked = action(targetId, "lock", 0, admin);
        assertThat(locked.getResponse().getStatus()).isEqualTo(200);
        assertThat(http.data(locked).path("version").asLong()).isEqualTo(1);
        assertThat(users.findById(targetId).orElseThrow().getStatus())
                .isEqualTo(AccountStatus.LOCKED);
        assertThat(getApi("/auth/me", oldToken).getResponse().getStatus()).isEqualTo(401);
        assertThatThrownBy(() -> token("barista.user")).isInstanceOf(AuthenticationFailure.class);
        assertThat(http.data(getApi("/users/statistics", admin)).path("lockedUsers").asInt())
                .isEqualTo(1);
        var unlocked = action(targetId, "unlock", 1, admin);
        assertThat(unlocked.getResponse().getStatus()).isEqualTo(200);
        assertThat(http.data(unlocked).path("version").asLong()).isEqualTo(2);
        assertThat(http.data(unlocked).path("onboardingStatus").asText()).isEqualTo("COMPLETED");
        assertThat(getApi("/auth/me", oldToken).getResponse().getStatus()).isEqualTo(401);
        assertThat(getApi("/auth/me", token("barista.user")).getResponse().getStatus())
                .isEqualTo(200);
        assertThat(http.data(getApi("/users/statistics", admin)).path("lockedUsers").asInt())
                .isZero();
    }

    @Test
    void selfLockInactiveAndStaleTransitionsAreRejectedWithoutChanges() throws Exception {
        assertThat(action(adminId, "lock", 0, admin).getResponse().getStatus()).isEqualTo(409);
        assertThat(action(targetId, "unlock", 0, admin).getResponse().getStatus()).isEqualTo(409);
        assertThat(action(targetId, "lock", 99, admin).getResponse().getStatus()).isEqualTo(409);
        Long inactive =
                account("inactive.user", "Inactive", Role.TRAINER, AccountStatus.INACTIVE).getId();
        for (String operation : List.of("lock", "unlock"))
            assertThat(action(inactive, operation, 0, admin).getResponse().getStatus())
                    .isEqualTo(409);
        assertThat(action(Long.MAX_VALUE, "lock", 0, admin).getResponse().getStatus())
                .isEqualTo(404);
        assertThat(action(0L, "lock", 0, admin).getResponse().getStatus()).isEqualTo(400);
        assertThat(users.findById(targetId).orElseThrow().getAuthorizationVersion()).isZero();
        assertThat(action(targetId, "lock", 0, admin).getResponse().getStatus()).isEqualTo(200);
        assertThat(action(targetId, "lock", 1, admin).getResponse().getStatus()).isEqualTo(409);
        assertThat(action(targetId, "unlock", 0, admin).getResponse().getStatus()).isEqualTo(409);
        assertThat(users.findById(targetId).orElseThrow().getStatus())
                .isEqualTo(AccountStatus.LOCKED);
    }

    @Test
    void strictMutationDtoRejectsMassAssignmentMissingFractionalAndInvalidVersions()
            throws Exception {
        for (String body :
                List.of(
                        "{}",
                        "{\"version\":null}",
                        "{\"version\":-1}",
                        "{\"version\":0.5}",
                        "{\"version\":\"0\"}",
                        "{\"version\":9223372036854775808}",
                        "{\"version\":0,\"role\":\"ADMIN\"}",
                        "{\"version\":0,\"status\":\"ACTIVE\"}")) {
            var result =
                    http.post("/users/" + targetId + "/lock", mapper.readTree(body), admin, null);
            assertThat(result.getResponse().getStatus()).as(body).isEqualTo(400);
        }
        assertThat(users.findById(targetId).orElseThrow().getStatus())
                .isEqualTo(AccountStatus.ACTIVE);
        assertThat(users.findById(targetId).orElseThrow().getAuthorizationVersion()).isZero();
    }

    @Test
    void writesDenyEachNonAdminAnonymousInvalidAndRevokedAdmin() throws Exception {
        for (Role role : List.of(Role.BARISTA, Role.TRAINER, Role.MANAGER)) {
            String username = "denied." + role.name().toLowerCase(Locale.ROOT);
            account(username, "Denied", role, AccountStatus.ACTIVE);
            for (String operation : List.of("lock", "unlock"))
                assertThat(
                                action(targetId, operation, 0, token(username))
                                        .getResponse()
                                        .getStatus())
                        .isEqualTo(403);
        }
        for (String operation : List.of("lock", "unlock")) {
            assertThat(action(targetId, operation, 0, null).getResponse().getStatus())
                    .isEqualTo(401);
            assertThat(action(targetId, operation, 0, "invalid").getResponse().getStatus())
                    .isEqualTo(401);
        }
        User actor = users.findById(adminId).orElseThrow();
        actor.changeStatus(AccountStatus.LOCKED);
        users.saveAndFlush(actor);
        assertThat(action(targetId, "lock", 0, admin).getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void pendingManagerLockUnlockInvalidatesContextWithoutBypassingApproval() throws Exception {
        registration.register(
                new RegistrationRequest("Candidate", "candidate.user", null, "abcdefgh"), "peer");
        String initial =
                authentication
                        .login(new LoginRequest("candidate.user", "abcdefgh"))
                        .onboardingToken();
        LoginResult pending = onboarding.select(initial, new RoleSelection(Set.of(Role.MANAGER)));
        Long candidate = users.findByUsername("candidate.user").orElseThrow().getId();
        long version = users.findById(candidate).orElseThrow().getAuthorizationVersion();
        assertThat(action(candidate, "lock", version, admin).getResponse().getStatus())
                .isEqualTo(200);
        assertThat(
                        http.post(
                                        "/auth/manager-requests/"
                                                + pending.approval().id()
                                                + "/approve",
                                        Map.of(),
                                        admin,
                                        null)
                                .getResponse()
                                .getStatus())
                .isEqualTo(409);
        assertThat(action(candidate, "unlock", version + 1, admin).getResponse().getStatus())
                .isEqualTo(200);
        assertThatThrownBy(() -> onboarding.state(pending.onboardingToken()))
                .isInstanceOf(AuthenticationFailure.class);
        LoginResult fresh = authentication.login(new LoginRequest("candidate.user", "abcdefgh"));
        assertThat(fresh.accessToken()).isNull();
        assertThat(fresh.onboardingStatus()).isEqualTo(OnboardingStatus.PENDING_APPROVAL);
        assertThat(users.findById(candidate).orElseThrow().getRoles()).isEmpty();
        assertThat(fresh.approval().status()).isEqualTo("PENDING");
        assertThat(
                        http.post(
                                        "/auth/manager-requests/"
                                                + pending.approval().id()
                                                + "/approve",
                                        Map.of(),
                                        admin,
                                        null)
                                .getResponse()
                                .getStatus())
                .isEqualTo(200);
        assertThat(
                        authentication
                                .login(new LoginRequest("candidate.user", "abcdefgh"))
                                .user()
                                .activeRoles())
                .containsExactly(Role.MANAGER);
    }

    @Test
    void concurrentStaleWritersHaveExactlyOneWinner() throws Exception {
        var pool = Executors.newFixedThreadPool(2);
        try {
            var gate = new CountDownLatch(1);
            Callable<Integer> call =
                    () -> {
                        gate.await();
                        return action(targetId, "lock", 0, admin).getResponse().getStatus();
                    };
            var first = pool.submit(call);
            var second = pool.submit(call);
            gate.countDown();
            assertThat(List.of(first.get(30, TimeUnit.SECONDS), second.get(30, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200, 409);
            assertThat(users.findById(targetId).orElseThrow().getAuthorizationVersion())
                    .isEqualTo(1);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void twoAdminsLockingEachOtherUseConsistentLockOrderAndRevalidateActor() throws Exception {
        Long secondId =
                account("second.admin", "Second Admin", Role.ADMIN, AccountStatus.ACTIVE).getId();
        String secondToken = token("second.admin");
        var pool = Executors.newFixedThreadPool(2);
        try {
            var gate = new CountDownLatch(1);
            var first =
                    pool.submit(
                            () -> {
                                gate.await();
                                return action(secondId, "lock", 0, admin).getResponse().getStatus();
                            });
            var second =
                    pool.submit(
                            () -> {
                                gate.await();
                                return action(adminId, "lock", 0, secondToken)
                                        .getResponse()
                                        .getStatus();
                            });
            gate.countDown();
            var results =
                    List.of(first.get(30, TimeUnit.SECONDS), second.get(30, TimeUnit.SECONDS));
            assertThat(Collections.frequency(results, 200)).isEqualTo(1);
            assertThat(results).allMatch(code -> code == 200 || code == 401 || code == 409);
            boolean firstLocked =
                    users.findById(adminId).orElseThrow().getStatus() == AccountStatus.LOCKED;
            assertThat(
                            getApi("/users", firstLocked ? admin : secondToken)
                                    .getResponse()
                                    .getStatus())
                    .isEqualTo(401);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void rollbackRestoresStatusVersionAndExistingTokenAndFacadeRejectsStaleActor()
            throws Exception {
        String targetToken = token("barista.user");
        User actor = users.findById(adminId).orElseThrow();
        var principal = IdentityMapper.current(actor, actor.getRoles());
        SecurityContextHolder.getContext()
                .setAuthentication(
                        new UsernamePasswordAuthenticationToken(principal, null, List.of()));
        try {
            new TransactionTemplate(transactions)
                    .executeWithoutResult(
                            state -> {
                                assertThat(management.changeStatus(targetId, 0, true).status())
                                        .isEqualTo(AccountStatus.LOCKED);
                                state.setRollbackOnly();
                            });
            assertThat(users.findById(targetId).orElseThrow().getAuthorizationVersion()).isZero();
            assertThat(getApi("/auth/me", targetToken).getResponse().getStatus()).isEqualTo(200);
            actor.changeStatus(AccountStatus.LOCKED);
            users.saveAndFlush(actor);
            SecurityContextHolder.getContext()
                    .setAuthentication(
                            new UsernamePasswordAuthenticationToken(principal, null, List.of()));
            assertThatThrownBy(() -> management.changeStatus(targetId, 0, true))
                    .isInstanceOf(UserManagementFailure.class)
                    .extracting(error -> ((UserManagementFailure) error).status())
                    .isEqualTo(401);
        } finally {
            SecurityContextHolder.clearContext();
        }
        assertThat(users.findById(targetId).orElseThrow().getStatus())
                .isEqualTo(AccountStatus.ACTIVE);
    }
}
