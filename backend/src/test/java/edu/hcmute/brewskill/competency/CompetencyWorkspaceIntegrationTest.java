package edu.hcmute.brewskill.competency;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import com.fasterxml.jackson.databind.*;
import edu.hcmute.brewskill.identity.IdentityTestInitializer;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.service.AuthenticationCompletion;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class CompetencyWorkspaceIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate jdbc;
    @Autowired UserRepository users;
    @Autowired AuthenticationCompletion completion;
    @Autowired javax.sql.DataSource dataSource;
    String token;
    final List<Long> programFixtures = new ArrayList<>();
    final List<Long> evidenceFixtures = new ArrayList<>();

    @AfterEach
    void removeOwnedProgramFixtures() {
        for (long id : evidenceFixtures) {
            jdbc.update(
                    "delete from criterion_scores where assessment_id in (select id from assessments where evidence_id=?)",
                    id);
            jdbc.update("delete from assessments where evidence_id=?", id);
            jdbc.update("delete from practice_evidence where id=?", id);
        }
        evidenceFixtures.clear();
        for (long id : programFixtures) {
            jdbc.update("delete from training_program_skills where program_id=?", id);
            jdbc.update("delete from training_programs where id=?", id);
        }
        programFixtures.clear();
    }

    @BeforeEach
    void prepare() {
        jdbc.update("delete from criterion_scores");
        jdbc.update("delete from assessments");
        jdbc.update("delete from practice_evidence");
        jdbc.update("delete from training_program_skills");
        jdbc.update("delete from competency_criteria");
        jdbc.update("delete from competency_skills");
        jdbc.update("delete from competency_groups");
        token = token(Role.TRAINER);
    }

    String token(Role role) {
        var user =
                users.saveAndFlush(
                        User.passwordUser(
                                "workspace." + UUID.randomUUID(),
                                null,
                                "Workspace test",
                                "unused-hash",
                                Set.of(role)));
        return completion.complete(user.getId(), user.getAuthorizationVersion()).accessToken();
    }

    JsonNode call(String method, String path, Object body, int expected) throws Exception {
        String[] parts = path.split("\\?", 2);
        var request =
                request(HttpMethod.valueOf(method), "/api" + parts[0])
                        .contextPath("/api")
                        .servletPath(parts[0]);
        if (parts.length > 1) request.param("version", parts[1].substring(8));
        if (token != null) request.header("Authorization", "Bearer " + token);
        else request.with(csrf());
        if (body != null)
            request.contentType("application/json").content(mapper.writeValueAsString(body));
        var response = mvc.perform(request).andReturn().getResponse();
        assertThat(response.getStatus()).as(response.getContentAsString()).isEqualTo(expected);
        return mapper.readTree(response.getContentAsString());
    }

    long group(String name) throws Exception {
        return call(
                        "POST",
                        "/competency/groups",
                        Map.of("name", name, "description", "Reusable"),
                        201)
                .path("data")
                .path("id")
                .asLong();
    }

    Map<String, Object> definition(String name, List<?> criteria) {
        return Map.of("name", name, "scoringScale", "ONE_TO_FIVE", "criteria", criteria);
    }

    JsonNode skill(long group) throws Exception {
        return call(
                        "POST",
                        "/competency/groups/" + group + "/skills",
                        definition(
                                "Dosing",
                                List.of(
                                        Map.of(
                                                "name",
                                                "Accuracy",
                                                "description",
                                                "Observe the dose"),
                                        Map.of("name", "Workflow"))),
                        201)
                .path("data");
    }

    List<Map<String, Object>> guide() {
        return java.util.stream.IntStream.rangeClosed(1, 5)
                .mapToObj(
                        i ->
                                Map.<String, Object>of(
                                        "minimum",
                                        i,
                                        "maximum",
                                        i,
                                        "level",
                                        "Level " + i,
                                        "description",
                                        "Observable performance " + i))
                .toList();
    }

    @Test
    void lifecyclePreservesChildStateAndHistoricalReferences() throws Exception {
        long group = group("Lifecycle");
        var skill = skill(group);
        long id = skill.path("id").asLong();
        call(
                "PUT",
                "/competency/skills/" + id + "/status",
                Map.of("status", "ARCHIVED", "version", 0),
                200);
        call(
                "PUT",
                "/competency/groups/" + group + "/status",
                Map.of("status", "ARCHIVED", "version", 0),
                200);
        call(
                "PUT",
                "/competency/skills/" + id + "/status",
                Map.of("status", "ACTIVE", "version", 1),
                409);
        call(
                "PUT",
                "/competency/groups/" + group + "/status",
                Map.of("status", "ACTIVE", "version", 1),
                200);
        assertThat(
                        jdbc.queryForObject(
                                "select status from competency_skills where id=?",
                                String.class,
                                id))
                .isEqualTo("ARCHIVED");
        call(
                "PUT",
                "/competency/skills/" + id + "/status",
                Map.of("status", "ACTIVE", "version", 1),
                200);
        call(
                "PUT",
                "/competency/groups/" + group + "/status",
                Map.of("status", "ARCHIVED", "version", 2),
                200);
        var workspace = call("GET", "/competency/workspace", null, 200).path("data");
        assertThat(workspace.path("skills").get(0).path("effectivelyActive").asBoolean()).isFalse();
        assertThat(call("GET", "/competency/groups", null, 200).path("data")).isEmpty();
        call("DELETE", "/competency/groups/" + group + "?version=3", null, 409);
    }

    @Test
    void deleteRequiresAnEmptyGroupAndCurrentVersion() throws Exception {
        long group = group("Empty");
        call("DELETE", "/competency/groups/" + group + "?version=1", null, 409);
        call("DELETE", "/competency/groups/" + group + "?version=0", null, 200);
        call("DELETE", "/competency/groups/" + group + "?version=0", null, 404);
    }

    @Test
    void guidesDescriptionsOrderAndCopiesAreIndependent() throws Exception {
        long group = group("Definitions");
        var original = skill(group);
        long id = original.path("id").asLong();
        var criteria =
                List.of(
                        Map.of(
                                "id",
                                original.path("criteria").get(1).path("id").asLong(),
                                "name",
                                "Workflow",
                                "description",
                                "Observe workflow",
                                "scoringGuide",
                                guide()),
                        Map.of(
                                "id",
                                original.path("criteria").get(0).path("id").asLong(),
                                "name",
                                "Accuracy"));
        var edited = new HashMap<>(definition("Dosing", criteria));
        edited.put("version", 0);
        var result = call("PUT", "/competency/skills/" + id, edited, 200).path("data");
        assertThat(result.path("criteria").get(0).path("name").asText()).isEqualTo("Workflow");
        assertThat(result.path("criteria").get(0).path("scoringGuide").size()).isEqualTo(5);
        var copy =
                call(
                                "POST",
                                "/competency/skills/" + id + "/duplicate",
                                Map.of("name", "Dosing Copy", "version", 1),
                                201)
                        .path("data");
        assertThat(copy.path("id").asLong()).isNotEqualTo(id);
        assertThat(copy.path("criteria").get(0).path("id"))
                .isNotEqualTo(result.path("criteria").get(0).path("id"));
        assertThat(copy.path("criteria").get(0).path("description").asText())
                .isEqualTo("Observe workflow");
        call(
                "PUT",
                "/competency/skills/" + copy.path("id").asLong() + "/status",
                Map.of("status", "ARCHIVED", "version", 0),
                200);
        var copiedGroup =
                call(
                                "POST",
                                "/competency/groups/" + group + "/duplicate",
                                Map.of("name", "Definitions Copy", "version", 0),
                                201)
                        .path("data");
        assertThat(copiedGroup.path("skillCount").asLong()).isEqualTo(1);
        var duplicate =
                call(
                                "GET",
                                "/competency/groups/" + copiedGroup.path("id").asLong() + "/skills",
                                null,
                                200)
                        .path("data")
                        .get(0);
        assertThat(duplicate.path("criteria").get(0).path("scoringGuide"))
                .isEqualTo(result.path("criteria").get(0).path("scoringGuide"));
        assertThat(duplicate.path("assessmentProtected").asBoolean()).isFalse();
    }

    @Test
    void rejectsDuplicateDefinitionsAndInvalidGuidesWithoutPartialWrites() throws Exception {
        long group = group("Names");
        var original = skill(group);
        call("POST", "/competency/groups", Map.of("name", "  nAmEs  "), 409);
        call(
                "POST",
                "/competency/groups/" + group + "/skills",
                definition(" dosing ", List.of(Map.of("name", "Other"))),
                409);
        call(
                "POST",
                "/competency/groups/" + group + "/skills",
                definition("Other", List.of(Map.of("name", "Same"), Map.of("name", " same "))),
                400);
        call(
                "POST",
                "/competency/groups/" + group + "/skills",
                definition(
                        "Bad rubric",
                        List.of(Map.of("name", "Bad", "scoringGuide", guide().subList(0, 4)))),
                400);
        call(
                "POST",
                "/competency/skills/" + original.path("id").asLong() + "/duplicate",
                Map.of("name", "Dosing", "version", 0),
                409);
        assertThat(jdbc.queryForObject("select count(*) from competency_skills", Long.class))
                .isEqualTo(1);
    }

    @Test
    void usageCountsOnlySafeAggregatesAndBlocksReferences() throws Exception {
        long group = group("Usage");
        var skill = skill(group);
        long id = skill.path("id").asLong();
        long actor = users.findAll().get(0).getId();
        long program =
                jdbc.queryForObject(
                        "insert into training_programs(name,target_date,created_by_id,assigned_trainer_id,created_at,updated_at) values ('Usage test',current_date,?,?,now(),now()) returning id",
                        Long.class,
                        actor,
                        actor);
        programFixtures.add(program);
        jdbc.update(
                "insert into training_program_skills(program_id,skill_id,linked_at) values (?,?,now())",
                program,
                id);
        long evidence =
                jdbc.queryForObject(
                        "insert into practice_evidence(barista_id,skill_id,file_url,status) values (?,?,'https://example.test/synthetic','PENDING') returning id",
                        Long.class,
                        actor,
                        id);
        evidenceFixtures.add(evidence);
        var usage =
                call("GET", "/competency/workspace", null, 200).path("data").path("usage").get(0);
        assertThat(usage.path("trainingPrograms").asLong()).isEqualTo(1);
        assertThat(usage.path("pendingEvidence").asLong()).isEqualTo(1);
        assertThat(usage.toString()).doesNotContain("barista", "fileUrl", "scoreValue");
        call(
                "PUT",
                "/competency/groups/" + group + "/status",
                Map.of("status", "ARCHIVED", "version", 0),
                409);
        call("DELETE", "/competency/skills/" + id + "?version=0", null, 409);
        long assessment =
                jdbc.queryForObject(
                        "insert into assessments(evidence_id,barista_id,trainer_id,total_score) values (?,?,?,88) returning id",
                        Long.class,
                        evidence,
                        actor,
                        actor);
        for (var criterion : skill.path("criteria"))
            jdbc.update(
                    "insert into criterion_scores(assessment_id,criterion_id,score_value) values (?,?,4)",
                    assessment,
                    criterion.path("id").asLong());
        usage = call("GET", "/competency/workspace", null, 200).path("data").path("usage").get(0);
        assertThat(usage.path("assessments").asLong()).isEqualTo(1);
    }

    @ParameterizedTest
    @EnumSource(
            value = Role.class,
            names = {"BARISTA", "ADMIN"})
    void unauthorizedRolesCannotReachAnyNewOperation(Role role) throws Exception {
        long group = group("Authorization");
        var skill = skill(group);
        token = token(role);
        newOperationsDenied(group, skill.path("id").asLong(), 403);
    }

    @Test
    void anonymousAndRevokedAccountsCannotMutate() throws Exception {
        long group = group("Revoked");
        var skill = skill(group);
        String saved = token;
        token = null;
        newOperationsDenied(group, skill.path("id").asLong(), 401);
        token = saved;
        jdbc.update("update users set authorization_version=authorization_version+1");
        newOperationsDenied(group, skill.path("id").asLong(), 401);
    }

    void newOperationsDenied(long group, long skill, int status) throws Exception {
        call("GET", "/competency/workspace", null, status);
        call("DELETE", "/competency/groups/" + group + "?version=0", null, status);
        for (String path : List.of("groups/" + group, "skills/" + skill)) {
            call(
                    "PUT",
                    "/competency/" + path + "/status",
                    Map.of("status", "ARCHIVED", "version", 0),
                    status);
            call(
                    "POST",
                    "/competency/" + path + "/duplicate",
                    Map.of("name", "Copy", "version", 0),
                    status);
        }
    }

    @Test
    void failedDeepCopyRollsBackEveryNewDefinition() throws Exception {
        long group = group("Legacy duplicate source");
        skill(group);
        jdbc.update(
                "insert into competency_skills(group_id,name,scoring_scale) values (?,'Dosing','ONE_TO_FIVE')",
                group);
        call(
                "POST",
                "/competency/groups/" + group + "/duplicate",
                Map.of("name", "Atomic copy", "version", 0),
                409);
        assertThat(
                        jdbc.queryForObject(
                                "select count(*) from competency_groups where name='Atomic copy'",
                                Long.class))
                .isZero();
        assertThat(
                        jdbc.queryForObject(
                                "select count(*) from competency_skills where group_id=?",
                                Long.class,
                                group))
                .isEqualTo(2);
    }

    @Test
    void protectedRubricsStayImmutableButIndependentCopiesRemainEditable() throws Exception {
        long group = group("Protected rubric");
        var source = skill(group);
        long id = source.path("id").asLong();
        jdbc.update("update competency_skills set assessment_protected=true where id=?", id);
        var input =
                new HashMap<>(
                        definition(
                                "Changed",
                                List.of(
                                        Map.of(
                                                "name",
                                                "Changed",
                                                "description",
                                                "New interpretation",
                                                "scoringGuide",
                                                guide()))));
        input.put("version", 0);
        call("PUT", "/competency/skills/" + id, input, 409);
        var copy =
                call(
                                "POST",
                                "/competency/skills/" + id + "/duplicate",
                                Map.of("name", "Independent rubric", "version", 0),
                                201)
                        .path("data");
        assertThat(copy.path("assessmentProtected").asBoolean()).isFalse();
        call("PUT", "/competency/skills/" + copy.path("id").asLong(), input, 200);
        assertThat(
                        jdbc.queryForObject(
                                "select name from competency_skills where id=?", String.class, id))
                .isEqualTo("Dosing");
    }

    @Test
    void v12UpgradePreservesLegacyRowsAndMigrationChecksums() throws Exception {
        String schema = "uc02_workspace_upgrade";
        var base =
                org.flywaydb.core.Flyway.configure()
                        .dataSource(dataSource)
                        .schemas(schema)
                        .defaultSchema(schema)
                        .target("12")
                        .load();
        base.migrate();
        var checksums =
                jdbc.queryForList(
                        "select version,checksum from "
                                + schema
                                + ".flyway_schema_history where version is not null order by installed_rank");
        jdbc.update(
                "insert into "
                        + schema
                        + ".competency_groups(id,name,description) values (700,'Legacy','Preserve')");
        jdbc.update(
                "insert into "
                        + schema
                        + ".competency_skills(id,group_id,name,scoring_scale) values (701,700,'Legacy skill','ONE_TO_FIVE')");
        jdbc.update(
                "insert into "
                        + schema
                        + ".competency_criteria(id,skill_id,name,description,position) values (702,701,'Legacy criterion','Existing description',0)");
        org.flywaydb.core.Flyway.configure()
                .dataSource(dataSource)
                .schemas(schema)
                .defaultSchema(schema)
                .target("13")
                .load()
                .migrate();
        assertThat(
                        jdbc.queryForList(
                                "select version,checksum from "
                                        + schema
                                        + ".flyway_schema_history where version is not null and version not in ('13', '14') order by installed_rank"))
                .isEqualTo(checksums);
        assertThat(
                        jdbc.queryForObject(
                                "select status from " + schema + ".competency_groups where id=700",
                                String.class))
                .isEqualTo("ACTIVE");
        assertThat(
                        jdbc.queryForObject(
                                "select created_at from "
                                        + schema
                                        + ".competency_groups where id=700",
                                java.time.OffsetDateTime.class))
                .isNull();
        assertThat(
                        jdbc.queryForObject(
                                "select scoring_guide::text from "
                                        + schema
                                        + ".competency_criteria where id=702",
                                String.class))
                .isEqualTo("[]");
    }
}
