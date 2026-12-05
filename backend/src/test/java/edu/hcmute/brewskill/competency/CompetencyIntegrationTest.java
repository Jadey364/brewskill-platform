package edu.hcmute.brewskill.competency;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import com.fasterxml.jackson.databind.*;
import edu.hcmute.brewskill.competency.service.*;
import edu.hcmute.brewskill.identity.IdentityTestInitializer;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.security.IdentityJwtAuthenticationConverter;
import edu.hcmute.brewskill.identity.service.AuthenticationCompletion;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.*;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class CompetencyIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate jdbc;
    @Autowired UserRepository users;
    @Autowired AuthenticationCompletion completion;
    @Autowired CompetencyAssessmentCatalog catalog;
    @Autowired CompetencyService service;
    @Autowired PlatformTransactionManager manager;
    @Autowired IdentityJwtAuthenticationConverter converter;
    @Autowired JwtDecoder decoder;
    @Autowired javax.sql.DataSource dataSource;
    private String token;

    @BeforeEach
    void setup() {
        jdbc.update("DELETE FROM competency_criteria");
        jdbc.update("DELETE FROM competency_skills");
        jdbc.update("DELETE FROM competency_groups");
        token = token(Role.TRAINER);
    }

    String token(Role role) {
        var user =
                users.saveAndFlush(
                        User.passwordUser(
                                "uc02." + UUID.randomUUID(),
                                null,
                                "UC02 test",
                                "unused-test-hash",
                                Set.of(role)));
        return completion.complete(user.getId(), user.getAuthorizationVersion()).accessToken();
    }

    MvcResult call(String method, String path, Object body, String bearer) throws Exception {
        String[] parts = path.split("\\?", 2);
        var request =
                request(HttpMethod.valueOf(method), "/api" + parts[0])
                        .contextPath("/api")
                        .servletPath(parts[0]);
        if (parts.length > 1) request.param("version", parts[1].substring("version=".length()));
        if (bearer != null) request.header("Authorization", "Bearer " + bearer);
        else request.with(csrf());
        if (body != null)
            request.contentType("application/json").content(mapper.writeValueAsString(body));
        return mvc.perform(request).andReturn();
    }

    JsonNode data(MvcResult response, int status) throws Exception {
        assertThat(response.getResponse().getStatus())
                .as(response.getResponse().getContentAsString())
                .isEqualTo(status);
        return mapper.readTree(response.getResponse().getContentAsString()).path("data");
    }

    Map<String, Object> groupInput(String name, Long version) {
        var input = new HashMap<String, Object>();
        input.put("name", name);
        input.put("description", "Description");
        if (version != null) input.put("version", version);
        return input;
    }

    Map<String, Object> skillInput(String name, String scale, Object criteria, Long version) {
        var input = new HashMap<String, Object>();
        input.put("name", name);
        input.put("scoringScale", scale);
        input.put("criteria", criteria);
        if (version != null) input.put("version", version);
        return input;
    }

    List<Map<String, Object>> criteria() {
        return List.of(Map.of("name", "Dose Accuracy"), Map.of("name", "Distribution Consistency"));
    }

    long group() throws Exception {
        return data(
                        call(
                                "POST",
                                "/competency/groups",
                                groupInput("Espresso Preparation", null),
                                token),
                        201)
                .path("id")
                .asLong();
    }

    JsonNode skill(long groupId) throws Exception {
        return data(
                call(
                        "POST",
                        "/competency/groups/" + groupId + "/skills",
                        skillInput("Dosing", "ONE_TO_FIVE", criteria(), null),
                        token),
                201);
    }

    String skills(long groupId) {
        return "/competency/groups/" + groupId + "/skills";
    }

    String skillPath(JsonNode skill) {
        return "/competency/skills/" + skill.path("id").asLong();
    }

    void authenticate() {
        SecurityContextHolder.getContext()
                .setAuthentication(converter.convert(decoder.decode(token)));
    }

    @ParameterizedTest
    @EnumSource(
            value = Role.class,
            names = {"TRAINER", "MANAGER"})
    void authorizedRolesCanManagePersistedHierarchy(Role role) throws Exception {
        token = token(role);
        long groupId = group();
        var created = skill(groupId);
        assertThat(created.path("criteria").size()).isEqualTo(2);
        assertThat(
                        data(call("GET", "/competency/groups", null, token), 200)
                                .get(0)
                                .path("skillCount")
                                .asInt())
                .isEqualTo(1);
        data(
                call(
                        "PUT",
                        "/competency/groups/" + groupId,
                        groupInput("Espresso Standards", 0L),
                        token),
                200);
        var editedCriteria =
                List.of(
                        Map.of(
                                "id",
                                created.path("criteria").get(1).path("id").asLong(),
                                "name",
                                "Even Distribution"),
                        Map.of("name", "Clean Workflow"));
        var edited =
                data(
                        call(
                                "PUT",
                                skillPath(created),
                                skillInput("Dosing revised", "ZERO_TO_HUNDRED", editedCriteria, 0L),
                                token),
                        200);
        assertThat(edited.path("criteria").get(0).path("id"))
                .isEqualTo(created.path("criteria").get(1).path("id"));
        var reloaded = data(call("GET", skills(groupId), null, token), 200).get(0);
        assertThat(reloaded).isEqualTo(edited);
        assertThat(reloaded.path("version").asLong()).isEqualTo(1);
        data(call("DELETE", skillPath(edited) + "?version=1", null, token), 200);
        assertThat(data(call("GET", skills(groupId), null, token), 200)).isEmpty();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM competency_criteria", Long.class))
                .isZero();
    }

    @Test
    void allManagementOperationsDenyAnonymousBaristaAndAdmin() throws Exception {
        long groupId = group();
        var skill = skill(groupId);
        for (String denied : Arrays.asList(null, token(Role.BARISTA), token(Role.ADMIN))) {
            int expected = denied == null ? 401 : 403;
            var operations =
                    List.of(
                            new Object[] {"GET", "/competency/groups", null},
                            new Object[] {"POST", "/competency/groups", groupInput("Denied", null)},
                            new Object[] {
                                "PUT", "/competency/groups/" + groupId, groupInput("Denied", 0L)
                            },
                            new Object[] {"GET", skills(groupId), null},
                            new Object[] {
                                "POST",
                                skills(groupId),
                                skillInput("Denied", "ONE_TO_FIVE", criteria(), null)
                            },
                            new Object[] {
                                "PUT",
                                skillPath(skill),
                                skillInput("Denied", "ONE_TO_FIVE", criteria(), 0L)
                            },
                            new Object[] {"DELETE", skillPath(skill) + "?version=0", null});
            for (var operation : operations)
                assertThat(
                                call(
                                                (String) operation[0],
                                                (String) operation[1],
                                                operation[2],
                                                denied)
                                        .getResponse()
                                        .getStatus())
                        .isEqualTo(expected);
        }
    }

    @Test
    void staleAndRevokedIdentitiesCannotAccessCompetency() throws Exception {
        var user =
                users.saveAndFlush(
                        User.passwordUser(
                                "uc02.revoke." + UUID.randomUUID(),
                                null,
                                "Revoked test",
                                "unused",
                                Set.of(Role.TRAINER)));
        var access =
                completion.complete(user.getId(), user.getAuthorizationVersion()).accessToken();
        jdbc.update(
                "UPDATE users SET authorization_version=authorization_version+1 WHERE id=?",
                user.getId());
        assertThat(call("GET", "/competency/groups", null, access).getResponse().getStatus())
                .isEqualTo(401);
    }

    @Test
    void validatesNamesCriteriaScalesLengthsAndParents() throws Exception {
        var missing = call("POST", "/competency/groups", groupInput("   ", null), token);
        assertThat(missing.getResponse().getStatus()).isEqualTo(400);
        assertThat(missing.getResponse().getContentAsString()).contains("Group Name is required.");
        assertThat(
                        call("POST", "/competency/groups", groupInput("x".repeat(201), null), token)
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
        long groupId = group();
        for (var invalid :
                List.of(
                        skillInput("", "ONE_TO_FIVE", criteria(), null),
                        skillInput("Name", "ONE_TO_FIVE", List.of(), null),
                        skillInput("Name", "ONE_TO_FIVE", List.of(Map.of("name", " ")), null),
                        skillInput("Name", "UNSUPPORTED", criteria(), null),
                        skillInput(
                                "Name",
                                "ONE_TO_FIVE",
                                List.of(Map.of("name", "x", "description", "x".repeat(2001))),
                                null),
                        skillInput(
                                "Name",
                                "ONE_TO_FIVE",
                                Collections.nCopies(101, Map.of("name", "x")),
                                null)))
            assertThat(call("POST", skills(groupId), invalid, token).getResponse().getStatus())
                    .isEqualTo(400);
        assertThat(
                        call(
                                        "POST",
                                        skills(Long.MAX_VALUE),
                                        skillInput("Name", "ONE_TO_FIVE", criteria(), null),
                                        token)
                                .getResponse()
                                .getStatus())
                .isEqualTo(404);
        assertThat(call("GET", skills(-1), null, token).getResponse().getStatus()).isEqualTo(400);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM competency_skills", Long.class))
                .isZero();
    }

    @Test
    void rejectsMalformedRequestsAndMissingVersions() throws Exception {
        long groupId = group();
        var skill = skill(groupId);
        assertThat(
                        call(
                                        "PUT",
                                        "/competency/groups/" + groupId,
                                        groupInput("Updated", null),
                                        token)
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
        assertThat(call("DELETE", skillPath(skill), null, token).getResponse().getStatus())
                .isEqualTo(400);
        assertThat(
                        call("DELETE", skillPath(skill) + "?version=-1", null, token)
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
        assertThat(
                        call("GET", "/competency/groups/not-a-number/skills", null, token)
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
        var unknown = groupInput("Test", null);
        unknown.put("unexpected", true);
        assertThat(call("POST", "/competency/groups", unknown, token).getResponse().getStatus())
                .isEqualTo(400);
    }

    @Test
    void rejectsDuplicateForeignAndNewCriterionIdsAtomically() throws Exception {
        long groupId = group();
        var first = skill(groupId);
        // Distinct names retain the foreign-criterion-ID test under E10 uniqueness.
        var second =
                data(
                        call(
                                "POST",
                                skills(groupId),
                                skillInput("Distribution", "ONE_TO_FIVE", criteria(), null),
                                token),
                        201);
        long firstId = first.path("criteria").get(0).path("id").asLong();
        long foreignId = second.path("criteria").get(0).path("id").asLong();
        for (var invalid :
                List.of(
                        List.of(
                                Map.of("id", firstId, "name", "One"),
                                Map.of("id", firstId, "name", "Two")),
                        List.of(Map.of("id", foreignId, "name", "Foreign"))))
            assertThat(
                            call(
                                            "PUT",
                                            skillPath(first),
                                            skillInput(
                                                    "Must roll back",
                                                    "ZERO_TO_HUNDRED",
                                                    invalid,
                                                    0L),
                                            token)
                                    .getResponse()
                                    .getStatus())
                    .isEqualTo(400);
        assertThat(
                        call(
                                        "POST",
                                        skills(groupId),
                                        skillInput(
                                                "Invalid",
                                                "ONE_TO_FIVE",
                                                List.of(Map.of("id", firstId, "name", "Existing")),
                                                null),
                                        token)
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
        assertThat(data(call("GET", skills(groupId), null, token), 200).get(0)).isEqualTo(first);
    }

    @Test
    void staleGroupSkillUpdatesAndDeletesReturnConflict() throws Exception {
        long groupId = group();
        var skill = skill(groupId);
        data(call("PUT", "/competency/groups/" + groupId, groupInput("Updated", 0L), token), 200);
        assertThat(
                        call("PUT", "/competency/groups/" + groupId, groupInput("Stale", 0L), token)
                                .getResponse()
                                .getStatus())
                .isEqualTo(409);
        data(
                call(
                        "PUT",
                        skillPath(skill),
                        skillInput("Updated", "ONE_TO_FIVE", criteria(), 0L),
                        token),
                200);
        assertThat(
                        call(
                                        "PUT",
                                        skillPath(skill),
                                        skillInput("Stale", "ONE_TO_FIVE", criteria(), 0L),
                                        token)
                                .getResponse()
                                .getStatus())
                .isEqualTo(409);
        assertThat(
                        call("DELETE", skillPath(skill) + "?version=0", null, token)
                                .getResponse()
                                .getStatus())
                .isEqualTo(409);
    }

    @Test
    void protectedProviderSnapshotBlocksDeleteAndHistoricalEdits() throws Exception {
        long groupId = group();
        var skill = skill(groupId);
        authenticate();
        try {
            var snapshot =
                    new TransactionTemplate(manager)
                            .execute(
                                    state ->
                                            catalog.protectForAssessment(
                                                    skill.path("id").asLong()));
            assertThat(snapshot.assessmentProtected()).isTrue();
            assertThat(snapshot.criteria()).hasSize(2);
        } finally {
            SecurityContextHolder.clearContext();
        }
        var deletion = call("DELETE", skillPath(skill) + "?version=1", null, token);
        assertThat(deletion.getResponse().getStatus()).isEqualTo(409);
        assertThat(deletion.getResponse().getContentAsString())
                .contains(
                        "Cannot delete skill because it is already linked to existing assessments. Consider archiving it instead.");
        assertThat(
                        call(
                                        "PUT",
                                        skillPath(skill),
                                        skillInput(
                                                "Historical edit",
                                                "ZERO_TO_HUNDRED",
                                                criteria(),
                                                1L),
                                        token)
                                .getResponse()
                                .getStatus())
                .isEqualTo(409);
        assertThat(
                        data(call("GET", skills(groupId), null, token), 200)
                                .get(0)
                                .path("name")
                                .asText())
                .isEqualTo("Dosing");
    }

    @Test
    void protectionRequiresTransactionAndRollsBackWithConsumerFailure() throws Exception {
        long groupId = group();
        var skill = skill(groupId);
        authenticate();
        try {
            assertThatThrownBy(() -> catalog.protectForAssessment(skill.path("id").asLong()))
                    .isInstanceOf(
                            org.springframework.transaction.IllegalTransactionStateException.class);
            new TransactionTemplate(manager)
                    .executeWithoutResult(
                            state -> {
                                catalog.protectForAssessment(skill.path("id").asLong());
                                state.setRollbackOnly();
                            });
        } finally {
            SecurityContextHolder.clearContext();
        }
        data(call("DELETE", skillPath(skill) + "?version=0", null, token), 200);
    }

    @Test
    void restrictiveConsumerForeignKeysRollbackEditsAndDeletion() throws Exception {
        long groupId = group();
        var skill = skill(groupId);
        jdbc.execute(
                "CREATE TABLE uc02_reference_fixture (criterion_id BIGINT REFERENCES competency_criteria(id) ON DELETE RESTRICT)");
        try {
            jdbc.update(
                    "INSERT INTO uc02_reference_fixture VALUES (?)",
                    skill.path("criteria").get(0).path("id").asLong());
            assertThat(
                            call(
                                            "PUT",
                                            skillPath(skill),
                                            skillInput(
                                                    "Must roll back",
                                                    "ZERO_TO_HUNDRED",
                                                    criteria(),
                                                    0L),
                                            token)
                                    .getResponse()
                                    .getStatus())
                    .isEqualTo(409);
            assertThat(
                            call("DELETE", skillPath(skill) + "?version=0", null, token)
                                    .getResponse()
                                    .getStatus())
                    .isEqualTo(409);
            assertThat(data(call("GET", skills(groupId), null, token), 200).get(0))
                    .isEqualTo(skill);
        } finally {
            jdbc.execute("DROP TABLE uc02_reference_fixture");
        }
    }

    @Test
    void concurrentUpdatesCannotSilentlyOverwriteEachOther() throws Exception {
        long groupId = group();
        var skill = skill(groupId);
        var pool = Executors.newFixedThreadPool(2);
        var gate = new CountDownLatch(1);
        try {
            List<Future<Integer>> results = new ArrayList<>();
            for (String name : List.of("First", "Second"))
                results.add(
                        pool.submit(
                                () -> {
                                    gate.await();
                                    return call(
                                                    "PUT",
                                                    skillPath(skill),
                                                    skillInput(name, "ONE_TO_FIVE", criteria(), 0L),
                                                    token)
                                            .getResponse()
                                            .getStatus();
                                }));
            gate.countDown();
            assertThat(
                            List.of(
                                    results.get(0).get(30, TimeUnit.SECONDS),
                                    results.get(1).get(30, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200, 409);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void serviceBoundaryAlsoRejectsBarista() {
        token = token(Role.BARISTA);
        authenticate();
        try {
            assertThatThrownBy(service::listGroups)
                    .isInstanceOf(CompetencyFailure.class)
                    .hasMessage("Access is denied.");
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void assessmentProtectionSerializesWithConcurrentDeletion() throws Exception {
        long groupId = group();
        var skill = skill(groupId);
        var pool = Executors.newFixedThreadPool(2);
        var protectedRow = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var deleting = new CountDownLatch(1);
        try {
            var protection =
                    pool.submit(
                            () -> {
                                authenticate();
                                try {
                                    new TransactionTemplate(manager)
                                            .executeWithoutResult(
                                                    state -> {
                                                        catalog.protectForAssessment(
                                                                skill.path("id").asLong());
                                                        protectedRow.countDown();
                                                        try {
                                                            if (!release.await(
                                                                    10, TimeUnit.SECONDS))
                                                                throw new IllegalStateException(
                                                                        "Test gate timed out");
                                                        } catch (InterruptedException error) {
                                                            Thread.currentThread().interrupt();
                                                            throw new IllegalStateException(error);
                                                        }
                                                    });
                                } finally {
                                    SecurityContextHolder.clearContext();
                                }
                            });
            assertThat(protectedRow.await(10, TimeUnit.SECONDS)).isTrue();
            var deletion =
                    pool.submit(
                            () -> {
                                deleting.countDown();
                                return call("DELETE", skillPath(skill) + "?version=0", null, token)
                                        .getResponse()
                                        .getStatus();
                            });
            assertThat(deleting.await(10, TimeUnit.SECONDS)).isTrue();
            assertThatThrownBy(() -> deletion.get(300, TimeUnit.MILLISECONDS))
                    .isInstanceOf(TimeoutException.class);
            release.countDown();
            protection.get(10, TimeUnit.SECONDS);
            assertThat(deletion.get(10, TimeUnit.SECONDS)).isEqualTo(409);
            assertThat(
                            data(call("GET", skills(groupId), null, token), 200)
                                    .get(0)
                                    .path("assessmentProtected")
                                    .asBoolean())
                    .isTrue();
        } finally {
            release.countDown();
            pool.shutdownNow();
        }
    }

    @Test
    void upgradesV7WithoutChangingExistingIdentityDataOrMigrationHistory() {
        String schema = "uc02_v7_upgrade_test";

        // Capture the current public history before any test operations
        var historyBefore =
                jdbc.queryForList(
                        "SELECT version,checksum FROM public.flyway_schema_history ORDER BY installed_rank");
        try {
            org.flywaydb.core.Flyway.configure()
                    .dataSource(dataSource)
                    .schemas(schema)
                    .defaultSchema(schema)
                    .target("7")
                    .load()
                    .migrate();

            var previous =
                    jdbc.queryForList(
                            "SELECT version,checksum FROM "
                                    + schema
                                    + ".flyway_schema_history WHERE version IS NOT NULL ORDER BY installed_rank");

            new TransactionTemplate(manager)
                    .executeWithoutResult(
                            state -> {
                                jdbc.execute("SET LOCAL search_path TO " + schema);
                                jdbc.update(
                                        "INSERT INTO users(username,password_hash,full_name,status) VALUES ('uc02.upgrade','synthetic-upgrade-hash','Legacy identity','ACTIVE')");
                            });

            org.flywaydb.core.Flyway.configure()
                    .dataSource(dataSource)
                    .schemas(schema)
                    .defaultSchema(schema)
                    .load()
                    .migrate();

            assertThat(
                            jdbc.queryForObject(
                                    "SELECT password_hash FROM "
                                            + schema
                                            + ".users WHERE username='uc02.upgrade'",
                                    String.class))
                    .isEqualTo("synthetic-upgrade-hash");

            assertThat(
                            jdbc.queryForList(
                                    "SELECT version,checksum FROM "
                                            + schema
                                            + ".flyway_schema_history WHERE version IS NOT NULL AND version::integer < 8 ORDER BY installed_rank"))
                    .isEqualTo(previous);

            assertThat(
                            jdbc.queryForObject(
                                    "SELECT count(*) FROM " + schema + ".competency_groups",
                                    Long.class))
                    .isZero();
        } finally {
            jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        }

        assertThat(jdbc.queryForObject("SELECT current_schema", String.class)).isEqualTo("public");

        // Verify the public schema history remained completely unchanged during the test
        var historyAfter =
                jdbc.queryForList(
                        "SELECT version,checksum FROM public.flyway_schema_history ORDER BY installed_rank");
        assertThat(historyAfter).isEqualTo(historyBefore);
    }

    @Test
    void databaseEnforcesParentAndScaleConstraints() throws Exception {
        long groupId = group();
        var skill = skill(groupId);
        assertThatThrownBy(() -> jdbc.update("DELETE FROM competency_groups WHERE id=?", groupId))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        assertThatThrownBy(
                        () ->
                                jdbc.update(
                                        "UPDATE competency_skills SET scoring_scale='INVALID' WHERE id=?",
                                        skill.path("id").asLong()))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        assertThatThrownBy(
                        () ->
                                jdbc.update(
                                        "UPDATE competency_skills SET group_id=? WHERE id=?",
                                        Long.MAX_VALUE,
                                        skill.path("id").asLong()))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }
}
