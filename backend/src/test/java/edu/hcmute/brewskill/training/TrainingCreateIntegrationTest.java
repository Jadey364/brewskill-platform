package edu.hcmute.brewskill.training;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import com.fasterxml.jackson.databind.*;
import edu.hcmute.brewskill.competency.dto.*;
import edu.hcmute.brewskill.competency.service.CompetencyService;
import edu.hcmute.brewskill.identity.IdentityTestInitializer;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.security.IdentityJwtAuthenticationConverter;
import edu.hcmute.brewskill.identity.service.*;
import edu.hcmute.brewskill.training.dto.ProgramInput;
import edu.hcmute.brewskill.training.service.*;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class TrainingCreateIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate jdbc;
    @Autowired UserRepository users;
    @Autowired AuthenticationCompletion completion;
    @Autowired IdentityJwtAuthenticationConverter converter;
    @Autowired JwtDecoder decoder;
    @Autowired CompetencyService competencies;
    @Autowired TrainingProgramService training;
    String trainerToken, managerToken, prefix;
    long trainer, manager, barista, secondBarista, skill, secondSkill;

    long user(Role role, String name) {
        return users.saveAndFlush(
                        User.passwordUser(
                                "s2." + UUID.randomUUID(),
                                null,
                                name,
                                "unused-test-hash",
                                Set.of(role)))
                .getId();
    }

    String token(long id) {
        var user = users.findById(id).orElseThrow();
        return completion.complete(id, user.getAuthorizationVersion()).accessToken();
    }

    void as(String token) {
        SecurityContextHolder.getContext()
                .setAuthentication(converter.convert(decoder.decode(token)));
    }

    void clean() {
        jdbc.update("DELETE FROM training_assignment_notices");
        jdbc.update("DELETE FROM training_program_enrollments");
        jdbc.update("DELETE FROM training_program_skills");
        jdbc.update("DELETE FROM training_programs");
    }

    @BeforeEach
    void setup() {
        clean();
        prefix = "S2 " + UUID.randomUUID();
        trainer = user(Role.TRAINER, prefix + " Trainer");
        manager = user(Role.MANAGER, prefix + " Manager");
        barista = user(Role.BARISTA, prefix + " Barista A");
        secondBarista = user(Role.BARISTA, prefix + " Barista B");
        trainerToken = token(trainer);
        managerToken = token(manager);
        as(trainerToken);
        var group = competencies.createGroup(new GroupInput(prefix, "", null));
        skill =
                competencies
                        .createSkill(
                                group.id(),
                                new SkillInput(
                                        "Dosing",
                                        "ONE_TO_FIVE",
                                        List.of(new CriterionInput(null, "Accuracy", "")),
                                        null))
                        .id();
        secondSkill =
                competencies
                        .createSkill(
                                group.id(),
                                new SkillInput(
                                        "Grinding",
                                        "ONE_TO_FIVE",
                                        List.of(new CriterionInput(null, "Accuracy", "")),
                                        null))
                        .id();
    }

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
        clean();
    }

    Map<String, Object> input() {
        var body = new HashMap<String, Object>();
        body.put("name", "  Espresso Foundations  ");
        body.put("description", "Core skills");
        body.put("targetDate", "2000-01-01");
        body.put("skillIds", List.of(skill, secondSkill));
        body.put("baristaIds", List.of(barista, secondBarista));
        return body;
    }

    MvcResult call(String method, String path, Object body, String bearer) throws Exception {
        SecurityContextHolder.clearContext();
        String[] parts = path.split("\\?", 2);
        var request =
                request(HttpMethod.valueOf(method), "/api" + parts[0])
                        .contextPath("/api")
                        .servletPath(parts[0]);
        if (parts.length > 1)
            for (String query : parts[1].split("&")) {
                String[] pair = query.split("=", 2);
                request.param(
                        pair[0],
                        java.net.URLDecoder.decode(
                                pair.length == 2 ? pair[1] : "",
                                java.nio.charset.StandardCharsets.UTF_8));
            }
        if (bearer != null) request.header("Authorization", "Bearer " + bearer);
        else request.with(csrf());
        if (body != null)
            request.contentType("application/json").content(mapper.writeValueAsString(body));
        return mvc.perform(request).andReturn();
    }

    JsonNode json(MvcResult result, int status) throws Exception {
        assertThat(result.getResponse().getStatus())
                .as(result.getResponse().getContentAsString())
                .isEqualTo(status);
        return mapper.readTree(result.getResponse().getContentAsString());
    }

    void empty() {
        for (String table :
                List.of(
                        "training_programs",
                        "training_program_skills",
                        "training_program_enrollments",
                        "training_assignment_notices"))
            assertThat(jdbc.queryForObject("SELECT count(*) FROM " + table, Integer.class))
                    .as(table)
                    .isZero();
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void trainerAndManagerCreateRealAggregateWithNoticePerActivation(boolean byManager)
            throws Exception {
        var body = input();
        if (byManager) body.put("assignedTrainerId", trainer);
        var response =
                json(
                        call(
                                "POST",
                                "/training-programs",
                                body,
                                byManager ? managerToken : trainerToken),
                        201);
        assertThat(response.path("message").asText())
                .isEqualTo("Training program created successfully.");
        var data = response.path("data");
        long id = data.path("id").asLong();
        assertThat(id).isPositive();
        assertThat(data.path("name").asText()).isEqualTo("Espresso Foundations");
        assertThat(data.path("status").asText()).isEqualTo("ACTIVE");
        assertThat(data.path("targetDate").asText()).isEqualTo("2000-01-01");
        assertThat(data.path("version").asLong()).isZero();
        assertThat(data.path("createdBy").path("id").asLong())
                .isEqualTo(byManager ? manager : trainer);
        assertThat(data.path("assignedTrainer").path("id").asLong()).isEqualTo(trainer);
        assertThat(data.path("skills").size()).isEqualTo(2);
        assertThat(data.path("baristas").size()).isEqualTo(2);
        assertThat(data.path("competencyCount").asInt()).isEqualTo(2);
        assertThat(data.path("assignedBaristaCount").asInt()).isEqualTo(2);
        assertThat(data.path("createdAt").asText()).isNotBlank();
        assertThat(data.path("updatedAt").asText()).isNotBlank();
        assertThat(
                        jdbc.queryForObject(
                                "SELECT count(*) FROM training_program_skills WHERE program_id=?",
                                Integer.class,
                                id))
                .isEqualTo(2);
        assertThat(
                        jdbc.queryForObject(
                                "SELECT count(*) FROM training_assignment_notices n JOIN training_program_enrollments e ON n.enrollment_id=e.id WHERE e.program_id=? AND n.activation_version=0 AND n.recipient_id=e.barista_id AND n.created_at=e.assigned_at",
                                Integer.class,
                                id))
                .isEqualTo(2);
        for (var item : data.path("baristas")) {
            assertThat(item.path("enrollmentId").asLong()).isPositive();
            assertThat(item.path("available").asBoolean()).isTrue();
            assertThat(item.has("authorizationVersion")).isFalse();
        }
    }

    @Test
    void exactRequiredMessagesAndInvalidBindingsLeaveNoRows() throws Exception {
        for (String field : List.of("name", "skillIds", "baristaIds")) {
            var body = input();
            body.put(field, field.equals("name") ? " " : List.of());
            var error = json(call("POST", "/training-programs", body, trainerToken), 400);
            String expected =
                    field.equals("name")
                            ? "Program Name is required."
                            : field.equals("skillIds")
                                    ? "A training program must have at least one competency linked."
                                    : "Please assign at least one Barista.";
            assertThat(error.path("message").asText()).isEqualTo(expected);
            empty();
        }
        for (Object date :
                Arrays.asList(null, "2026-02-30", "2026-12-01T12:00:00Z", List.of(2026, 12, 1))) {
            var body = input();
            body.put("targetDate", date);
            json(call("POST", "/training-programs", body, trainerToken), 400);
            empty();
        }
        for (var bad :
                List.of(
                        List.of(0L),
                        List.of(-1L),
                        List.of(skill, skill),
                        Arrays.asList(skill, null),
                        List.of(1.5),
                        List.of("1"),
                        Collections.nCopies(1001, skill))) {
            var body = input();
            body.put("skillIds", bad);
            json(call("POST", "/training-programs", body, trainerToken), 400);
            empty();
        }
        for (String field : List.of("name", "description")) {
            var body = input();
            body.put(field, "x".repeat(field.equals("name") ? 201 : 2001));
            json(call("POST", "/training-programs", body, trainerToken), 400);
            empty();
        }
    }

    @Test
    void everyForbiddenWriteFieldAndExplicitNullVersionIsRejected() throws Exception {
        for (String field :
                List.of(
                        "createdById",
                        "actorId",
                        "role",
                        "status",
                        "createdAt",
                        "downstreamReferenced",
                        "activationVersion",
                        "recipientId",
                        "unknown",
                        "version")) {
            var body = input();
            body.put(field, field.equals("version") ? null : "forbidden");
            json(call("POST", "/training-programs", body, trainerToken), 400);
            empty();
        }
        var body = input();
        body.put("version", 0);
        json(call("POST", "/training-programs", body, trainerToken), 400);
        empty();
    }

    @Test
    void rolesScopeRevocationAndUnfinishedRoutesPreserveDenyByDefault() throws Exception {
        json(call("POST", "/training-programs", input(), null), 401);
        for (Role role : List.of(Role.BARISTA, Role.ADMIN))
            json(
                    call("POST", "/training-programs", input(), token(user(role, prefix + role))),
                    403);
        var body = input();
        body.put("assignedTrainerId", user(Role.TRAINER, prefix + " Other"));
        json(call("POST", "/training-programs", body, trainerToken), 403);
        json(call("POST", "/training-programs", input(), managerToken), 400);
        for (String path : List.of("/training/my-programs", "/training/assignment-notices"))
            json(call("GET", path, null, trainerToken), 403);
        json(call("GET", "/training-programs", null, trainerToken), 200);
        json(call("GET", "/training-programs/1", null, trainerToken), 404);
        json(call("PUT", "/training-programs/1", input(), managerToken), 400);
        json(call("GET", "/users", null, managerToken), 403);
        json(call("GET", "/users", null, trainerToken), 403);
        jdbc.update(
                "UPDATE users SET status='LOCKED',authorization_version=authorization_version+1 WHERE id=?",
                trainer);
        json(call("POST", "/training-programs", input(), trainerToken), 401);
        empty();
    }

    @Test
    void selectedReferencesAreRevalidatedAndStableSkillIdsUseLatestVersion() throws Exception {
        var body = input();
        body.put("baristaIds", List.of(trainer));
        json(call("POST", "/training-programs", body, trainerToken), 400);
        body = input();
        body.put("skillIds", List.of(Long.MAX_VALUE));
        json(call("POST", "/training-programs", body, trainerToken), 400);
        for (String status : List.of("LOCKED", "INACTIVE")) {
            jdbc.update(
                    "UPDATE users SET status=?,authorization_version=authorization_version+1 WHERE id=?",
                    status,
                    barista);
            json(call("POST", "/training-programs", input(), trainerToken), 400);
            empty();
        }
        long incomplete =
                users.saveAndFlush(
                                User.publicRegistration(
                                        "s2." + UUID.randomUUID(),
                                        null,
                                        prefix + " Pending",
                                        "unused-test-hash"))
                        .getId();
        body = input();
        body.put("baristaIds", List.of(incomplete));
        json(call("POST", "/training-programs", body, trainerToken), 400);
        jdbc.update("UPDATE users SET status='ACTIVE' WHERE id=?", barista);
        jdbc.update(
                "UPDATE competency_skills SET name='Current Dosing',version=version+1 WHERE id=?",
                skill);
        var data =
                json(call("POST", "/training-programs", input(), trainerToken), 201).path("data");
        assertThat(data.path("skills").findValuesAsText("name")).contains("Current Dosing");
    }

    @Test
    void selectorTotalsFilteringOrderingAndMinimalProjectionAreReal() throws Exception {
        String query =
                "?search="
                        + java.net.URLEncoder.encode(
                                prefix, java.nio.charset.StandardCharsets.UTF_8)
                        + "&size=1";
        var first =
                json(
                                call(
                                        "GET",
                                        "/training-programs/assignment-options/baristas" + query,
                                        null,
                                        trainerToken),
                                200)
                        .path("data");
        assertThat(first.path("totalElements").asInt()).isEqualTo(2);
        assertThat(first.path("totalPages").asInt()).isEqualTo(2);
        assertThat(first.path("items").get(0).path("id").asLong()).isEqualTo(barista);
        assertThat(first.path("items").get(0).path("email").isNull()).isTrue();
        var fields = new HashSet<String>();
        first.path("items").get(0).fieldNames().forEachRemaining(fields::add);
        assertThat(fields)
                .containsExactlyInAnyOrder(
                        "id", "fullName", "email", "activeProgramCount", "username");
        assertThat(first.path("items").get(0).path("username").asText())
                .isEqualTo(users.findById(barista).orElseThrow().getUsername());
        assertThat(first.path("items").get(0).path("activeProgramCount").asLong()).isZero();
        var second =
                json(
                                call(
                                        "GET",
                                        "/training-programs/assignment-options/baristas"
                                                + query
                                                + "&page=1",
                                        null,
                                        managerToken),
                                200)
                        .path("data");
        assertThat(second.path("items").get(0).path("id").asLong()).isEqualTo(secondBarista);
        var emptyPage =
                json(
                                call(
                                        "GET",
                                        "/training-programs/assignment-options/baristas"
                                                + query
                                                + "&page=9",
                                        null,
                                        trainerToken),
                                200)
                        .path("data");
        assertThat(emptyPage.path("items").isEmpty()).isTrue();
        assertThat(emptyPage.path("totalElements").asInt()).isEqualTo(2);
        json(
                call("GET", "/training-programs/assignment-options/trainers", null, trainerToken),
                403);
        var selected =
                json(
                                call(
                                        "GET",
                                        "/training-programs/assignment-options/trainers" + query,
                                        null,
                                        managerToken),
                                200)
                        .path("data");
        assertThat(selected.path("totalElements").asInt()).isEqualTo(1);
        for (String suffix :
                List.of(
                        "?page=-1",
                        "?size=0",
                        "?size=101",
                        "?page=2147483647&size=100",
                        "?page=bad",
                        "?search=" + "x".repeat(255)))
            json(
                    call(
                            "GET",
                            "/training-programs/assignment-options/baristas" + suffix,
                            null,
                            trainerToken),
                    400);
        assertThat(
                        json(
                                        call(
                                                "GET",
                                                "/training-programs/assignment-options/baristas?search=%25",
                                                null,
                                                trainerToken),
                                        200)
                                .path("data")
                                .path("totalElements")
                                .asLong())
                .isZero();
        jdbc.update(
                "UPDATE users SET status='LOCKED',authorization_version=authorization_version+1 WHERE id=?",
                barista);
        assertThat(
                        json(
                                        call(
                                                "GET",
                                                "/training-programs/assignment-options/baristas"
                                                        + query,
                                                null,
                                                trainerToken),
                                        200)
                                .path("data")
                                .path("totalElements")
                                .asInt())
                .isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "training_programs",
                "training_program_skills",
                "training_program_enrollments",
                "training_assignment_notices"
            })
    void actualPersistenceFailuresAtEachPhaseRollBackEveryBusinessRow(String table)
            throws Exception {
        jdbc.execute(
                "CREATE FUNCTION public.uc03_s2_reject() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN RAISE EXCEPTION 'Synthetic S2 persistence failure' USING ERRCODE='23514'; END $$");
        jdbc.execute(
                "CREATE TRIGGER uc03_s2_reject BEFORE INSERT ON "
                        + table
                        + " FOR EACH ROW EXECUTE FUNCTION public.uc03_s2_reject()");
        try {
            var result = json(call("POST", "/training-programs", input(), trainerToken), 500);
            assertThat(result.toString()).doesNotContain("Synthetic", "23514", "SQLException");
            empty();
        } finally {
            jdbc.execute("DROP TRIGGER uc03_s2_reject ON " + table);
            jdbc.execute("DROP FUNCTION public.uc03_s2_reject()");
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"users", "competency_skills"})
    void realConcurrentReferenceLocksReturnBoundedConflictAndNoPartialWrite(String table)
            throws Exception {
        try (var connection = Objects.requireNonNull(jdbc.getDataSource()).getConnection()) {
            connection.setAutoCommit(false);
            long id = table.equals("users") ? barista : skill;
            try (var statement =
                    connection.prepareStatement(
                            "SELECT id FROM " + table + " WHERE id=? FOR UPDATE")) {
                statement.setLong(1, id);
                statement.executeQuery().close();
            }
            long started = System.nanoTime();
            json(call("POST", "/training-programs", input(), trainerToken), 409);
            assertThat(java.time.Duration.ofNanos(System.nanoTime() - started))
                    .isLessThan(java.time.Duration.ofSeconds(5));
            empty();
            connection.rollback();
        }
        json(call("POST", "/training-programs", input(), trainerToken), 201);
    }

    @Test
    void directServiceCreateAlsoOwnsTransactionAndAuthorization() {
        as(trainerToken);
        var created =
                training.create(
                        new ProgramInput(
                                "Direct",
                                "",
                                LocalDate.of(2000, 1, 1),
                                null,
                                List.of(skill),
                                List.of(barista),
                                null));
        assertThat(created.id()).isPositive();
        as(token(user(Role.ADMIN, prefix + " Admin")));
        assertThatThrownBy(
                        () ->
                                training.create(
                                        new ProgramInput(
                                                "Denied",
                                                "",
                                                LocalDate.now(),
                                                trainer,
                                                List.of(skill),
                                                List.of(barista),
                                                null)))
                .isInstanceOf(TrainingFailure.class);
    }
}
