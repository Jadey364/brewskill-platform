package edu.hcmute.brewskill.identity;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.entity.User;
import jakarta.servlet.http.Cookie;
import java.time.Instant;
import java.util.*;
import java.util.function.Consumer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class AuthenticationIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder passwords;
    @Autowired JwtEncoder encoder;
    @Autowired JdbcTemplate jdbc;
    @Autowired org.springframework.transaction.PlatformTransactionManager transactions;
    private User user;
    private static final String PASSWORD = "Only a test password!";
    private static String passwordHash;

    @BeforeEach
    void provisionSingleRoleAccount() {
        jdbc.update("DELETE FROM auth_request_limits");
        users.deleteAll();
        if (passwordHash == null) passwordHash = passwords.encode(PASSWORD);
        user =
                users.saveAndFlush(
                        User.passwordUser(
                                "example.user",
                                "example@example.test",
                                "Example User",
                                passwordHash,
                                Set.of(Role.BARISTA)));
    }

    private MvcResult login(String identifier, String password) throws Exception {
        return loginPayload(Map.of("identifier", identifier, "password", password));
    }

    private MvcResult loginPayload(Map<String, Object> payload) throws Exception {
        MvcResult csrf =
                mvc.perform(get("/api/auth/csrf").contextPath("/api").servletPath("/auth/csrf"))
                        .andExpect(status().isOk())
                        .andReturn();
        JsonNode details = mapper.readTree(csrf.getResponse().getContentAsString()).path("data");
        Cookie cookie = csrf.getResponse().getCookie("XSRF-TOKEN");
        assertThat(cookie).isNotNull();
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.getPath()).isEqualTo("/api");
        return mvc.perform(
                        post("/api/auth/login")
                                .contextPath("/api")
                                .servletPath("/auth/login")
                                .cookie(cookie)
                                .header(
                                        details.path("headerName").asText(),
                                        details.path("token").asText())
                                .contentType("application/json")
                                .content(mapper.writeValueAsString(payload)))
                .andReturn();
    }

    private String token() throws Exception {
        MvcResult result = login("example.user", PASSWORD);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        return mapper.readTree(result.getResponse().getContentAsString())
                .path("data")
                .path("accessToken")
                .asText();
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "example.user",
                "EXAMPLE.USER",
                "example@example.test",
                " EXAMPLE@EXAMPLE.TEST "
            })
    void logsInByCanonicalUsernameOrEmailAndReturnsAuthoritativeIdentity(String identifier)
            throws Exception {
        MvcResult result = login(identifier, PASSWORD);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        JsonNode data = mapper.readTree(result.getResponse().getContentAsString()).path("data");
        assertThat(data.path("user").path("activeRoles").get(0).asText()).isEqualTo("BARISTA");
        assertThat(data.path("expiresIn").asLong()).isEqualTo(300);
        assertThat(result.getResponse().getContentAsString())
                .doesNotContain(passwordHash, PASSWORD, "googleSubject", "authorizationVersion");
        mvc.perform(
                        get("/api/auth/me")
                                .contextPath("/api")
                                .servletPath("/auth/me")
                                .header(
                                        "Authorization",
                                        "Bearer " + data.path("accessToken").asText()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userId").value(user.getId()))
                .andExpect(
                        header().string(
                                        "Cache-Control",
                                        org.hamcrest.Matchers.containsString("no-store")));
        assertThat(
                        passwords.matches(
                                PASSWORD,
                                users.findById(user.getId()).orElseThrow().getPasswordHash()))
                .isTrue();
        assertThat(passwordHash).startsWith("$2a$12$").isNotEqualTo(PASSWORD);
    }

    @Test
    void unknownUserAndIncorrectPasswordHaveTheSameSafeError() throws Exception {
        for (String name : List.of("unknown.user", "example.user")) {
            MvcResult result = login(name, "wrong password");
            assertThat(result.getResponse().getStatus()).isEqualTo(401);
            assertThat(
                            mapper.readTree(result.getResponse().getContentAsString())
                                    .path("code")
                                    .asText())
                    .isEqualTo("INVALID_CREDENTIALS");
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"LOCKED", "INACTIVE"})
    void rejectsUnavailableAccountsAfterPasswordVerification(String status) throws Exception {
        user.changeStatus(AccountStatus.valueOf(status));
        users.saveAndFlush(user);
        assertThat(login("example.user", PASSWORD).getResponse().getStatus()).isEqualTo(403);
        assertThat(login("example.user", "wrong").getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void rejectsMissingOversizedMultibyteAndUnknownFields() throws Exception {
        assertThat(login("", "").getResponse().getStatus()).isEqualTo(400);
        assertThat(login("example.user", "é".repeat(37)).getResponse().getStatus()).isEqualTo(400);
        assertThat(login("x".repeat(255), PASSWORD).getResponse().getStatus()).isEqualTo(400);
        assertThat(
                        loginPayload(
                                        Map.of(
                                                "identifier",
                                                "example.user",
                                                "password",
                                                "test",
                                                "activeRoles",
                                                List.of("ADMIN")))
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
    }

    @Test
    void credentialsCannotBypassCsrfEvenWithABearerHeader() throws Exception {
        String access = token();
        for (String bearer : List.of("forged", access)) {
            mvc.perform(
                            post("/api/auth/login")
                                    .contextPath("/api")
                                    .servletPath("/auth/login")
                                    .header("Authorization", "Bearer " + bearer)
                                    .contentType("application/json")
                                    .content("{}"))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        }
        MvcResult csrf =
                mvc.perform(get("/api/auth/csrf").contextPath("/api").servletPath("/auth/csrf"))
                        .andReturn();
        mvc.perform(
                        post("/api/auth/login")
                                .contextPath("/api")
                                .servletPath("/auth/login")
                                .cookie(csrf.getResponse().getCookie("XSRF-TOKEN"))
                                .header("X-XSRF-TOKEN", "wrong")
                                .contentType("application/json")
                                .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsMultipleRoleGrantsWithoutChangingTheExistingIdentity() throws Exception {
        String existing = token();
        assertThatIllegalArgumentException()
                .isThrownBy(() -> user.replaceRoles(Set.of(Role.BARISTA, Role.TRAINER)));
        assertThatThrownBy(
                        () ->
                                jdbc.update(
                                        "INSERT INTO user_roles(user_id,role) VALUES (?, 'TRAINER')",
                                        user.getId()))
                .isInstanceOf(DataIntegrityViolationException.class);
        mvc.perform(
                        get("/api/auth/me")
                                .contextPath("/api")
                                .servletPath("/auth/me")
                                .header("Authorization", "Bearer " + existing))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.assignedRoles.length()").value(1));
    }

    @Test
    void singleRoleJwtMatchesAssignedDefaultsAndDatabaseRejectsEmptyDefaults() throws Exception {
        String access = token();
        mvc.perform(
                        get("/api/auth/me")
                                .contextPath("/api")
                                .servletPath("/auth/me")
                                .header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.activeRoles.length()").value(1))
                .andExpect(jsonPath("$.data.defaultActiveRoles[0]").value("BARISTA"));
        assertThatThrownBy(
                        () ->
                                jdbc.update(
                                        "DELETE FROM user_default_roles WHERE user_id=?",
                                        user.getId()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void revokesTokensImmediatelyAfterLockOrRoleChangeAndNeverInheritsAdminPrivileges()
            throws Exception {
        String old = token();
        user.replaceRoles(Set.of(Role.TRAINER));
        User changed = users.saveAndFlush(user);
        assertThat(changed.getAuthorizationVersion()).isGreaterThan(0);
        mvc.perform(
                        get("/api/auth/me")
                                .contextPath("/api")
                                .servletPath("/auth/me")
                                .header("Authorization", "Bearer " + old))
                .andExpect(status().isUnauthorized());
        String trainer = token();
        changed.changeStatus(AccountStatus.LOCKED);
        users.saveAndFlush(changed);
        mvc.perform(
                        get("/api/auth/me")
                                .contextPath("/api")
                                .servletPath("/auth/me")
                                .header("Authorization", "Bearer " + trainer))
                .andExpect(status().isUnauthorized());
        changed = users.findById(user.getId()).orElseThrow();
        changed.changeStatus(AccountStatus.ACTIVE);
        changed.replaceRoles(Set.of(Role.ADMIN));
        users.saveAndFlush(changed);
        String admin = token();
        mvc.perform(
                        get("/api/users")
                                .contextPath("/api")
                                .servletPath("/users")
                                .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk());
        for (String path : List.of("/practice/pending", "/auth/refresh", "/auth/logout")) {
            mvc.perform(
                            get("/api" + path)
                                    .contextPath("/api")
                                    .header("Authorization", "Bearer " + admin))
                    .andExpect(status().isForbidden());
        }
        // Explicitly test the assessment POST endpoint
        mvc.perform(
                        post("/api/assessments/submit")
                                .contextPath("/api")
                                .header("Authorization", "Bearer " + admin)
                                .contentType("application/json")
                                .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsAnonymousForgedAndDeletedIdentities() throws Exception {
        mvc.perform(get("/api/auth/me").contextPath("/api").servletPath("/auth/me"))
                .andExpect(status().isUnauthorized());
        String good = token();
        String forged = good.substring(0, good.lastIndexOf('.') + 1) + "invalid";
        mvc.perform(
                        get("/api/auth/me")
                                .contextPath("/api")
                                .servletPath("/auth/me")
                                .header("Authorization", "Bearer " + forged))
                .andExpect(status().isUnauthorized());
        users.deleteById(user.getId());
        mvc.perform(
                        get("/api/auth/me")
                                .contextPath("/api")
                                .servletPath("/auth/me")
                                .header("Authorization", "Bearer " + good))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void everySupportedRoleHasOnlyItsAuthorityAndDeniesOtherRoleApis() throws Exception {
        for (Role role : Role.values()) {
            user = users.findById(user.getId()).orElseThrow();
            user.replaceRoles(Set.of(role));
            user = users.saveAndFlush(user);
            String access = token();
            var claims =
                    new com.fasterxml.jackson.databind.ObjectMapper()
                            .readTree(
                                    java.util.Base64.getUrlDecoder()
                                            .decode(access.split("\\.")[1]));
            assertThat(claims.path("roles").size()).isEqualTo(1);
            assertThat(claims.path("roles").get(0).asText()).isEqualTo(role.name());
            for (String path : List.of("/practice/pending", "/users")) {
                int expected;
                if (path.equals("/users")) {
                    expected = role == Role.ADMIN ? 200 : 403;
                } else {
                    expected = (role == Role.TRAINER || role == Role.MANAGER) ? 200 : 403;
                }
                mvc.perform(
                                get("/api" + path)
                                        .contextPath("/api")
                                        .header("Authorization", "Bearer " + access))
                        .andExpect(status().is(expected));
            }
            if (role != Role.ADMIN)
                mvc.perform(
                                get("/api/auth/manager-requests")
                                        .contextPath("/api")
                                        .servletPath("/auth/manager-requests")
                                        .header("Authorization", "Bearer " + access))
                        .andExpect(status().isForbidden());
        }
    }

    private String signedToken(Consumer<JwtClaimsSet.Builder> mutation) {
        UUID session = UUID.randomUUID();
        jdbc.update(
                "INSERT INTO identity_refresh_sessions(id,user_id,authorization_version,remember_me,authentication_method,created_at,expires_at) VALUES (?,?,?,false,'PASSWORD',now(),now()+interval '1 day')",
                session,
                user.getId(),
                user.getAuthorizationVersion());
        Instant now = Instant.now();
        JwtClaimsSet.Builder claims =
                JwtClaimsSet.builder()
                        .issuer("brewskill")
                        .audience(List.of("brewskill-api"))
                        .subject(user.getId().toString())
                        .id(UUID.randomUUID().toString())
                        .issuedAt(now)
                        .expiresAt(now.plusSeconds(300))
                        .claim("token_use", "access")
                        .claim("ver", 0L)
                        .claim("sid", session.toString())
                        .claim("roles", List.of("BARISTA"));
        mutation.accept(claims);
        return encoder.encode(
                        JwtEncoderParameters.from(
                                JwsHeader.with(SignatureAlgorithm.RS256).build(), claims.build()))
                .getTokenValue();
    }

    @Test
    void rejectsSignedTokensWithInvalidIssuerAudienceTypeDatesRolesOrVersion() throws Exception {
        List<Consumer<JwtClaimsSet.Builder>> mutations =
                List.of(
                        c -> c.issuer("wrong"),
                        c -> c.audience(List.of("other")),
                        c -> c.claim("token_use", "refresh"),
                        c ->
                                c.issuedAt(Instant.now().minusSeconds(600))
                                        .expiresAt(Instant.now().minusSeconds(300)),
                        c ->
                                c.issuedAt(Instant.now().plusSeconds(60))
                                        .expiresAt(Instant.now().plusSeconds(120)),
                        c -> c.claim("roles", List.of("ADMIN")),
                        c -> c.claim("roles", List.of("BARISTA", "TRAINER")),
                        c -> c.claim("roles", List.of()),
                        c -> c.claim("roles", "ADMIN"),
                        c -> c.subject("not-a-user"),
                        c -> c.claim("ver", 2L),
                        c -> c.claim("ver", 0.5),
                        c -> c.id(""),
                        c -> c.claims(map -> map.remove("exp")),
                        c -> c.claims(map -> map.remove("iat")),
                        c -> c.expiresAt(Instant.now().plusSeconds(3600)));
        for (Consumer<JwtClaimsSet.Builder> mutation : mutations) {
            mvc.perform(
                            get("/api/auth/me")
                                    .contextPath("/api")
                                    .servletPath("/auth/me")
                                    .header("Authorization", "Bearer " + signedToken(mutation)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        }
    }

    @Test
    void databaseEnforcesCanonicalUniquenessForeignKeysAndRoleValues() {
        assertThatThrownBy(
                        () ->
                                users.saveAndFlush(
                                        User.passwordUser(
                                                "another",
                                                "EXAMPLE@EXAMPLE.TEST",
                                                "Other",
                                                passwordHash,
                                                Set.of(Role.TRAINER))))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(
                        () ->
                                jdbc.update(
                                        "INSERT INTO user_roles(user_id,role) VALUES (?, 'UNKNOWN')",
                                        user.getId()))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(
                        () ->
                                jdbc.update(
                                        "INSERT INTO user_roles(user_id,role) VALUES (-1, 'ADMIN')"))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(
                        () ->
                                jdbc.update(
                                        "INSERT INTO user_roles(user_id,role) VALUES (?, 'BARISTA')",
                                        user.getId()))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(
                        () ->
                                jdbc.update(
                                        "UPDATE users SET email='UPPER@example.test' WHERE id=?",
                                        user.getId()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void concurrentAdminBootstrapIsIdempotentAndPreservesTheStoredHash() throws Exception {
        String bootstrapPassword = "Concurrent-bootstrap-password!";
        var properties =
                new edu.hcmute.brewskill.identity.config.AuthenticationProperties(
                        "brewskill",
                        "brewskill-api",
                        java.time.Duration.ofMinutes(5),
                        null,
                        null,
                        false,
                        new edu.hcmute.brewskill.identity.config.AuthenticationProperties.Bootstrap(
                                true,
                                "test.admin",
                                "test.admin@example.test",
                                "Test Admin",
                                bootstrapPassword));
        var environment = new org.springframework.mock.env.MockEnvironment();
        environment.setActiveProfiles("dev");
        var bootstrap =
                new edu.hcmute.brewskill.identity.config.DevelopmentAdminBootstrap(
                        properties, environment, users, passwords);
        var executor = java.util.concurrent.Executors.newFixedThreadPool(2);
        try {
            java.util.concurrent.Callable<Void> start =
                    () -> {
                        new org.springframework.transaction.support.TransactionTemplate(
                                        transactions)
                                .executeWithoutResult(status -> bootstrap.run(null));
                        return null;
                    };
            for (var future : executor.invokeAll(List.of(start, start)))
                future.get(30, java.util.concurrent.TimeUnit.SECONDS);
            User admin = users.findByIdentifier("test.admin").orElseThrow();
            assertThat(admin.getRoles()).containsExactly(Role.ADMIN);
            assertThat(passwords.matches(bootstrapPassword, admin.getPasswordHash())).isTrue();
            String originalHash = admin.getPasswordHash();
            start.call();
            assertThat(users.findByIdentifier("test.admin").orElseThrow().getPasswordHash())
                    .isEqualTo(originalHash);
            assertThat(users.count()).isEqualTo(2);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void forwardMigrationPreservesLegacyUsersRolesAndGrants() {
        jdbc.execute("CREATE SCHEMA legacy_upgrade_test");
        try {
            var flyway =
                    org.flywaydb.core.Flyway.configure()
                            .dataSource(jdbc.getDataSource())
                            .schemas("legacy_upgrade_test")
                            .defaultSchema("legacy_upgrade_test")
                            .target("1")
                            .load();
            flyway.migrate();
            jdbc.update(
                    "INSERT INTO legacy_upgrade_test.users(username,email,password_hash,full_name,status) VALUES ('legacy','legacy@example.test',?,'Legacy User','ACTIVE')",
                    passwordHash);
            Long id =
                    jdbc.queryForObject(
                            "SELECT id FROM legacy_upgrade_test.users WHERE username='legacy'",
                            Long.class);
            jdbc.update(
                    "INSERT INTO legacy_upgrade_test.user_roles(user_id,role) VALUES (?,'TRAINER')",
                    id);
            UUID grantId = UUID.randomUUID();
            jdbc.update(
                    "INSERT INTO legacy_upgrade_test.auth_grants(id,user_id,active_role,token_hash,remember_me,expires_at) VALUES (?,?,'TRAINER',?,false,now()+interval '1 hour')",
                    grantId,
                    id,
                    UUID.randomUUID().toString());
            var upgrade =
                    org.flywaydb.core.Flyway.configure()
                            .dataSource(jdbc.getDataSource())
                            .schemas("legacy_upgrade_test")
                            .defaultSchema("legacy_upgrade_test")
                            .load();
            upgrade.migrate();
            assertThat(upgrade.validateWithResult().validationSuccessful).isTrue();
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT checksum FROM legacy_upgrade_test.flyway_schema_history WHERE version='1'",
                                    Integer.class))
                    .isEqualTo(-1798850963);
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT password_hash FROM legacy_upgrade_test.users WHERE id=?",
                                    String.class,
                                    id))
                    .isEqualTo(passwordHash);
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT authorization_version FROM legacy_upgrade_test.users WHERE id=?",
                                    Long.class,
                                    id))
                    .isZero();
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT count(*) FROM legacy_upgrade_test.auth_grants WHERE id=?",
                                    Integer.class,
                                    grantId))
                    .isEqualTo(1);

        } finally {
            jdbc.execute("DROP SCHEMA legacy_upgrade_test CASCADE");
        }
    }
}
