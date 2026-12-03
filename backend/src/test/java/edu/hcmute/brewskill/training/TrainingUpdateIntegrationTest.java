package edu.hcmute.brewskill.training;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import com.fasterxml.jackson.databind.*;
import edu.hcmute.brewskill.competency.dto.*;
import edu.hcmute.brewskill.competency.service.CompetencyService;
import edu.hcmute.brewskill.identity.IdentityTestInitializer;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.security.IdentityJwtAuthenticationConverter;
import edu.hcmute.brewskill.identity.service.AuthenticationCompletion;
import edu.hcmute.brewskill.training.service.TrainingParticipationFacade;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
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
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class TrainingUpdateIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate jdbc;
    @Autowired UserRepository users;
    @Autowired AuthenticationCompletion completion;
    @Autowired IdentityJwtAuthenticationConverter converter;
    @Autowired JwtDecoder decoder;
    @Autowired CompetencyService competencies;
    @Autowired TrainingParticipationFacade participation;
    @Autowired PlatformTransactionManager transactions;
    long manager, trainer, otherTrainer, barista, secondBarista, thirdBarista;
    long skill, secondSkill, thirdSkill, programId;
    String managerToken, trainerToken;
    JsonNode initial;

    long user(Role role) {
        return users.saveAndFlush(
                        User.passwordUser(
                                "s4." + UUID.randomUUID(),
                                null,
                                "S4 " + role,
                                "unused-test-hash",
                                Set.of(role)))
                .getId();
    }

    String token(long id) {
        return completion
                .complete(id, users.findById(id).orElseThrow().getAuthorizationVersion())
                .accessToken();
    }

    void as(String token) {
        SecurityContextHolder.getContext()
                .setAuthentication(converter.convert(decoder.decode(token)));
    }

    void clean() {
        for (String table :
                List.of(
                        "training_assignment_notices",
                        "training_program_enrollments",
                        "training_program_skills",
                        "training_programs")) jdbc.update("DELETE FROM " + table);
    }

    @BeforeEach
    void setup() throws Exception {
        clean();
        manager = user(Role.MANAGER);
        trainer = user(Role.TRAINER);
        otherTrainer = user(Role.TRAINER);
        barista = user(Role.BARISTA);
        secondBarista = user(Role.BARISTA);
        thirdBarista = user(Role.BARISTA);
        managerToken = token(manager);
        trainerToken = token(trainer);
        as(trainerToken);
        var group = competencies.createGroup(new GroupInput("S4 " + UUID.randomUUID(), "", null));
        var ids = new ArrayList<Long>();
        for (String name : List.of("Dosing", "Grinding", "Extraction"))
            ids.add(
                    competencies
                            .createSkill(
                                    group.id(),
                                    new SkillInput(
                                            name,
                                            "ONE_TO_FIVE",
                                            List.of(new CriterionInput(null, "Accuracy", "")),
                                            null))
                            .id());
        skill = ids.get(0);
        secondSkill = ids.get(1);
        thirdSkill = ids.get(2);
        var input = input();
        input.remove("version");
        initial = result(call("POST", "/training-programs", input, managerToken), 201).path("data");
        programId = initial.path("id").asLong();
        // Compare retained timestamps at PostgreSQL's persisted precision.
        initial =
                result(call("GET", "/training-programs/" + programId, null, managerToken), 200)
                        .path("data");
    }

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
        clean();
    }

    Map<String, Object> input() {
        var body = new HashMap<String, Object>();
        body.put("name", " Updated Espresso ");
        body.put("description", "Updated objectives");
        body.put("targetDate", "2000-02-29");
        body.put("assignedTrainerId", trainer);
        body.put("skillIds", List.of(skill, secondSkill));
        body.put("baristaIds", List.of(barista, secondBarista));
        body.put("version", 0);
        return body;
    }

    MvcResult call(String method, String path, Object body, String bearer) throws Exception {
        SecurityContextHolder.clearContext();
        var req =
                request(HttpMethod.valueOf(method), "/api" + path)
                        .contextPath("/api")
                        .servletPath(path);
        if (bearer != null) req.header("Authorization", "Bearer " + bearer);
        else req.with(csrf());
        if (body != null)
            req.contentType("application/json").content(mapper.writeValueAsString(body));
        return mvc.perform(req).andReturn();
    }

    JsonNode result(MvcResult response, int status) throws Exception {
        assertThat(response.getResponse().getStatus())
                .as(response.getResponse().getContentAsString())
                .isEqualTo(status);
        return mapper.readTree(response.getResponse().getContentAsString());
    }

    JsonNode update(Map<String, Object> body, String bearer, int status) throws Exception {
        return result(call("PUT", "/training-programs/" + programId, body, bearer), status);
    }

    String snapshot() {
        return jdbc.queryForObject(
                "SELECT md5(coalesce(string_agg(value,E'\\n' order by kind,id),'')) FROM (SELECT 'p' kind,id,row_to_json(t)::text value FROM training_programs t UNION ALL SELECT 's',id,row_to_json(t)::text FROM training_program_skills t UNION ALL SELECT 'e',id,row_to_json(t)::text FROM training_program_enrollments t UNION ALL SELECT 'n',id,row_to_json(t)::text FROM training_assignment_notices t) x",
                String.class);
    }

    long countNotices() {
        return jdbc.queryForObject("SELECT count(*) FROM training_assignment_notices", Long.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"MANAGER", "TRAINER"})
    void metadataEditPreservesCreatorStableAssociationsAndActivationTimes(String role)
            throws Exception {
        var body = input();
        body.put("name", "  Metadata edit  ");
        var response = update(body, role.equals("MANAGER") ? managerToken : trainerToken, 200);
        assertThat(response.path("message").asText())
                .isEqualTo("Training program updated successfully.");
        var view = response.path("data");
        assertThat(view.path("name").asText()).isEqualTo("Metadata edit");
        assertThat(view.path("version").asLong()).isEqualTo(1);
        assertThat(view.path("createdBy")).isEqualTo(initial.path("createdBy"));
        assertThat(view.path("createdAt")).isEqualTo(initial.path("createdAt"));
        assertThat(view.path("skills")).isEqualTo(initial.path("skills"));
        assertThat(view.path("baristas")).isEqualTo(initial.path("baristas"));
        assertThat(view.path("status").asText()).isEqualTo("ACTIVE");
        assertThat(view.path("targetDate").asText()).isEqualTo("2000-02-29");
        assertThat(view.path("updatedAt").asText())
                .isNotEqualTo(initial.path("updatedAt").asText());
        assertThat(countNotices()).isEqualTo(2);
    }

    @Test
    void differentialRetirementAndReactivationPreserveIdsAndImmutableNoticeHistory()
            throws Exception {
        long oldLink = initial.path("skills").get(1).path("linkId").asLong();
        long oldEnrollment = initial.path("baristas").get(1).path("enrollmentId").asLong();
        String oldAssigned =
                jdbc.queryForObject(
                        "SELECT created_at::text FROM training_assignment_notices WHERE enrollment_id=?",
                        String.class,
                        oldEnrollment);
        var body = input();
        body.put("skillIds", List.of(skill, thirdSkill));
        body.put("baristaIds", List.of(barista, thirdBarista));
        var changed = update(body, managerToken, 200).path("data");
        assertThat(changed.path("version").asLong()).isEqualTo(1);
        assertThat(changed.path("skills").get(0)).isEqualTo(initial.path("skills").get(0));
        assertThat(changed.path("baristas").get(0)).isEqualTo(initial.path("baristas").get(0));
        assertThat(
                        jdbc.queryForObject(
                                "SELECT removed_at IS NOT NULL FROM training_program_skills WHERE id=?",
                                Boolean.class,
                                oldLink))
                .isTrue();
        assertThat(
                        jdbc.queryForObject(
                                "SELECT removed_at IS NOT NULL FROM training_program_enrollments WHERE id=?",
                                Boolean.class,
                                oldEnrollment))
                .isTrue();
        assertThat(countNotices()).isEqualTo(3);
        var restore = input();
        restore.put("version", 1);
        var restored = update(restore, managerToken, 200).path("data");
        assertThat(restored.path("version").asLong()).isEqualTo(2);
        assertThat(restored.path("skills").get(1).path("linkId").asLong()).isEqualTo(oldLink);
        assertThat(restored.path("baristas").get(1).path("enrollmentId").asLong())
                .isEqualTo(oldEnrollment);
        assertThat(
                        jdbc.queryForObject(
                                "SELECT activation_version FROM training_program_enrollments WHERE id=?",
                                Long.class,
                                oldEnrollment))
                .isEqualTo(1);
        assertThat(countNotices()).isEqualTo(4);
        as(token(secondBarista));
        var history =
                result(call("GET", "/training/assignment-notices", null, token(secondBarista)), 200)
                        .path("data")
                        .path("items");
        assertThat(history).hasSize(2);
        assertThat(history.get(0).path("assignmentActive").asBoolean()).isTrue();
        assertThat(history.get(0).path("enrollmentActivationVersion").asLong()).isEqualTo(1);
        assertThat(history.get(1).path("assignmentActive").asBoolean()).isFalse();
        assertThat(
                        jdbc.queryForObject(
                                "SELECT created_at::text FROM training_assignment_notices WHERE enrollment_id=? AND activation_version=0",
                                String.class,
                                oldEnrollment))
                .isEqualTo(oldAssigned);
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "missing-version",
                "null-version",
                "negative-version",
                "text-version",
                "fraction-version",
                "overflow-version",
                "name",
                "long-name",
                "description",
                "date",
                "null-date",
                "skills",
                "baristas",
                "duplicate-skill",
                "duplicate-barista",
                "missing-skill",
                "missing-user",
                "wrong-barista",
                "null-skill",
                "forged-creator",
                "status",
                "unknown"
            })
    void malformedOrForbiddenUpdateNeverMutatesAnyBusinessRow(String defect) throws Exception {
        var body = input();
        switch (defect) {
            case "missing-version" -> body.remove("version");
            case "null-version" -> body.put("version", null);
            case "negative-version" -> body.put("version", -1);
            case "text-version" -> body.put("version", "0");
            case "fraction-version" -> body.put("version", 0.5);
            case "overflow-version" ->
                    body.put("version", new java.math.BigInteger("9223372036854775808"));
            case "name" -> body.put("name", "  ");
            case "long-name" -> body.put("name", "a".repeat(201));
            case "description" -> body.put("description", "a".repeat(2001));
            case "date" -> body.put("targetDate", "2026-02-30");
            case "null-date" -> body.put("targetDate", null);
            case "skills" -> body.put("skillIds", List.of());
            case "baristas" -> body.put("baristaIds", List.of());
            case "duplicate-skill" -> body.put("skillIds", List.of(skill, skill));
            case "duplicate-barista" -> body.put("baristaIds", List.of(barista, barista));
            case "missing-skill" -> body.put("skillIds", List.of(Long.MAX_VALUE));
            case "missing-user" -> body.put("baristaIds", List.of(Long.MAX_VALUE));
            case "wrong-barista" -> body.put("baristaIds", List.of(trainer));
            case "null-skill" -> body.put("skillIds", Arrays.asList(skill, null));
            case "forged-creator" -> body.put("createdById", otherTrainer);
            case "status" -> body.put("status", "COMPLETED");
            default -> body.put("unexpected", true);
        }
        var before = snapshot();
        assertThat(update(body, managerToken, 400).path("code").asText())
                .isEqualTo("VALIDATION_ERROR");
        assertThat(snapshot()).isEqualTo(before);
    }

    @ParameterizedTest
    @ValueSource(strings = {"BARISTA", "ADMIN"})
    void forbiddenManagementRolesCannotUpdate(Role role) throws Exception {
        var before = snapshot();
        update(input(), token(user(role)), 403);
        assertThat(snapshot()).isEqualTo(before);
    }

    @Test
    void inaccessibleAndUnknownProgramRemainIndistinguishableWithAnotherTrainerInPayload()
            throws Exception {
        var before = snapshot();
        var bearer = token(otherTrainer);
        var denied = update(input(), bearer, 404);
        var absent =
                result(call("PUT", "/training-programs/" + Long.MAX_VALUE, input(), bearer), 404);
        assertThat(denied.path("code")).isEqualTo(absent.path("code"));
        assertThat(denied.path("message")).isEqualTo(absent.path("message"));
        assertThat(snapshot()).isEqualTo(before);
    }

    @Test
    void responsibleScopeNotCreatorControlsEditAndOtherTrainerCannotBeAssignedByTrainer()
            throws Exception {
        var body = input();
        body.put("assignedTrainerId", otherTrainer);
        update(body, trainerToken, 403);
        body.put("assignedTrainerId", otherTrainer);
        body.remove("version");
        var created = input();
        created.remove("version");
        var mine =
                result(call("POST", "/training-programs", created, trainerToken), 201).path("data");
        long ownId = mine.path("id").asLong();
        var reassign = input();
        reassign.put("assignedTrainerId", otherTrainer);
        result(call("PUT", "/training-programs/" + ownId, reassign, managerToken), 200);
        var staleCreator = input();
        staleCreator.put("version", 1);
        var denied =
                result(call("PUT", "/training-programs/" + ownId, staleCreator, trainerToken), 404);
        var missing =
                result(
                        call(
                                "PUT",
                                "/training-programs/9223372036854775807",
                                staleCreator,
                                trainerToken),
                        404);
        assertThat(denied.path("code")).isEqualTo(missing.path("code"));
        assertThat(denied.path("message")).isEqualTo(missing.path("message"));
        assertThat(
                        jdbc.queryForObject(
                                "SELECT created_by_id FROM training_programs WHERE id=?",
                                Long.class,
                                ownId))
                .isEqualTo(trainer);
    }

    @Test
    void unavailableRetainedAssignmentsAllowMetadataButNotNewWork() throws Exception {
        jdbc.update(
                "UPDATE users SET status='LOCKED',authorization_version=authorization_version+1 WHERE id=?",
                secondBarista);
        jdbc.update(
                "UPDATE users SET status='INACTIVE',authorization_version=authorization_version+1 WHERE id=?",
                trainer);
        var metadata = update(input(), managerToken, 200).path("data");
        assertThat(metadata.path("baristas").get(1).path("available").asBoolean()).isFalse();
        assertThat(metadata.path("assignedTrainer").path("id").asLong()).isEqualTo(trainer);
        var add = input();
        add.put("version", 1);
        add.put("baristaIds", List.of(barista, secondBarista, thirdBarista));
        var before = snapshot();
        update(add, managerToken, 400);
        assertThat(snapshot()).isEqualTo(before);
        add.put("assignedTrainerId", otherTrainer);
        assertThat(
                        update(add, managerToken, 200)
                                .path("data")
                                .path("assignedTrainer")
                                .path("id")
                                .asLong())
                .isEqualTo(otherTrainer);
    }

    @Test
    void reactivatingUnavailableEnrollmentIsRejectedWithoutChangingHistory() throws Exception {
        var remove = input();
        remove.put("baristaIds", List.of(barista));
        update(remove, managerToken, 200);
        jdbc.update(
                "UPDATE users SET status='LOCKED',authorization_version=authorization_version+1 WHERE id=?",
                secondBarista);
        var restore = input();
        restore.put("version", 1);
        var before = snapshot();
        update(restore, managerToken, 400);
        assertThat(snapshot()).isEqualTo(before);
    }

    void protect() {
        as(token(barista));
        new TransactionTemplate(transactions)
                .executeWithoutResult(
                        status -> participation.requireSubmissionScope(programId, skill));
        SecurityContextHolder.clearContext();
    }

    @ParameterizedTest
    @ValueSource(strings = {"skill", "enrollment", "trainer"})
    void historicalProtectionRejectsDestructiveEditsAtomically(String kind) throws Exception {
        protect();
        var body = input();
        body.put("version", 1);
        if (kind.equals("skill")) body.put("skillIds", List.of(secondSkill));
        else if (kind.equals("enrollment")) body.put("baristaIds", List.of(secondBarista));
        else body.put("assignedTrainerId", otherTrainer);
        var before = snapshot();
        assertThat(update(body, managerToken, 409).path("code").asText())
                .isEqualTo("ASSOCIATION_IN_USE");
        assertThat(snapshot()).isEqualTo(before);
    }

    @Test
    void protectedProgramStillAllowsMetadataAndPermissionHintsRemainAuthoritative()
            throws Exception {
        protect();
        var body = input();
        body.put("version", 1);
        var view = update(body, managerToken, 200).path("data");
        assertThat(view.path("canReassignTrainer").asBoolean()).isFalse();
        assertThat(view.path("skills").get(0).path("referenced").asBoolean()).isTrue();
        assertThat(view.path("baristas").get(0).path("referenced").asBoolean()).isTrue();
        assertThat(view.path("version").asLong()).isEqualTo(2);
        assertThat(countNotices()).isEqualTo(2);
    }

    @Test
    void staleOriginalVersionDoesNotOverwriteFirstCommittedEdit() throws Exception {
        var first = input();
        first.put("name", "First writer");
        update(first, managerToken, 200);
        var before = snapshot();
        var stale = input();
        stale.put("name", "Stale writer");
        assertThat(update(stale, trainerToken, 409).path("code").asText())
                .isEqualTo("STALE_VERSION");
        assertThat(snapshot()).isEqualTo(before);
    }

    @Test
    void concurrentWritersCommitExactlyOneVersionAndNeverSilentlyOverwrite() throws Exception {
        var pool = Executors.newFixedThreadPool(2);
        var start = new CountDownLatch(1);
        try {
            var one =
                    pool.submit(
                            () -> {
                                start.await();
                                var body = input();
                                body.put("name", "Concurrent one");
                                return call(
                                        "PUT",
                                        "/training-programs/" + programId,
                                        body,
                                        managerToken);
                            });
            var two =
                    pool.submit(
                            () -> {
                                start.await();
                                var body = input();
                                body.put("name", "Concurrent two");
                                return call(
                                        "PUT",
                                        "/training-programs/" + programId,
                                        body,
                                        trainerToken);
                            });
            start.countDown();
            var responses = List.of(one.get(30, TimeUnit.SECONDS), two.get(30, TimeUnit.SECONDS));
            assertThat(responses.stream().map(r -> r.getResponse().getStatus()))
                    .containsExactlyInAnyOrder(200, 409);
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT version FROM training_programs WHERE id=?",
                                    Long.class,
                                    programId))
                    .isEqualTo(1);
            assertThat(countNotices()).isEqualTo(2);
        } finally {
            pool.shutdownNow();
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"users", "training_programs", "competency_skills"})
    void boundedLocksRejectConflictsAndRollBack(String table) throws Exception {
        long id =
                table.equals("users")
                        ? secondBarista
                        : table.equals("training_programs") ? programId : skill;
        try (var connection = Objects.requireNonNull(jdbc.getDataSource()).getConnection()) {
            connection.setAutoCommit(false);
            try (var lock =
                    connection.prepareStatement(
                            "SELECT id FROM " + table + " WHERE id=? FOR UPDATE")) {
                lock.setLong(1, id);
                lock.executeQuery().close();
            }
            try {
                var before = snapshot();
                long started = System.nanoTime();
                assertThat(update(input(), managerToken, 409).path("code").asText())
                        .isEqualTo("ASSIGNMENT_CONFLICT");
                assertThat(Duration.ofNanos(System.nanoTime() - started))
                        .isLessThan(Duration.ofSeconds(5));
                assertThat(snapshot()).isEqualTo(before);
            } finally {
                connection.rollback();
            }
        }
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "training_programs",
                "training_program_skills",
                "training_program_enrollments",
                "training_assignment_notices"
            })
    void persistenceFailureAtEachUpdatePhaseRollsBackMetadataAssociationsVersionAndNotices(
            String table) throws Exception {
        jdbc.execute(
                "CREATE FUNCTION public.uc03_s4_reject() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN RAISE EXCEPTION 'Synthetic S4 persistence failure' USING ERRCODE='23514'; END $$");
        jdbc.execute(
                "CREATE TRIGGER uc03_s4_reject BEFORE INSERT OR UPDATE ON "
                        + table
                        + " FOR EACH ROW EXECUTE FUNCTION public.uc03_s4_reject()");
        try {
            var body = input();
            body.put("name", "Must roll back");
            body.put("skillIds", List.of(skill, thirdSkill));
            body.put("baristaIds", List.of(barista, thirdBarista));
            var before = snapshot();
            var response = update(body, managerToken, 500);
            assertThat(response.toString()).doesNotContain("Synthetic", "23514", "SQLException");
            assertThat(snapshot()).isEqualTo(before);
        } finally {
            jdbc.execute("DROP TRIGGER uc03_s4_reject ON " + table);
            jdbc.execute("DROP FUNCTION public.uc03_s4_reject()");
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"LOCKED", "INACTIVE", "STALE"})
    void changedActingIdentityFailsBeforeAnyProgramMutation(String state) throws Exception {
        if (state.equals("STALE"))
            jdbc.update(
                    "UPDATE users SET authorization_version=authorization_version+1 WHERE id=?",
                    manager);
        else
            jdbc.update(
                    "UPDATE users SET status=?,authorization_version=authorization_version+1 WHERE id=?",
                    state,
                    manager);
        var before = snapshot();
        update(input(), managerToken, 401);
        assertThat(snapshot()).isEqualTo(before);
    }
}
