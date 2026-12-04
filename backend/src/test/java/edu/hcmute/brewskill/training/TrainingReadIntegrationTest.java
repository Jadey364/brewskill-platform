package edu.hcmute.brewskill.training;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.fasterxml.jackson.databind.*;
import edu.hcmute.brewskill.competency.dto.*;
import edu.hcmute.brewskill.competency.service.*;
import edu.hcmute.brewskill.identity.IdentityTestInitializer;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.security.IdentityJwtAuthenticationConverter;
import edu.hcmute.brewskill.identity.service.*;
import edu.hcmute.brewskill.training.dao.*;
import edu.hcmute.brewskill.training.dto.ProgramInput;
import edu.hcmute.brewskill.training.service.*;
import jakarta.persistence.EntityManagerFactory;
import java.time.*;
import java.util.*;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.*;
import org.springframework.transaction.*;
import org.springframework.transaction.support.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class TrainingReadIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate jdbc;
    @Autowired UserRepository users;
    @Autowired AuthenticationCompletion completion;
    @Autowired IdentityJwtAuthenticationConverter converter;
    @Autowired JwtDecoder decoder;
    @Autowired CompetencyService competencies;
    @Autowired TrainingSkillCatalog skills;
    @Autowired TrainingIdentityCatalog accounts;
    @Autowired TrainingProgramService training;
    @Autowired TrainingParticipationFacade participation;
    @Autowired AssignmentNoticeService notices;
    @Autowired TrainingProgramRepository programs;
    @Autowired AssignmentNoticeRepository noticeRows;
    @Autowired PlatformTransactionManager transactions;
    @Autowired EntityManagerFactory entityManagers;
    final List<Long> fixtureUsers = new ArrayList<>();
    final Map<Long, String> tokens = new HashMap<>();
    long manager, trainer, otherTrainer, barista, peer, admin, skill, secondSkill, a, b, c;

    long user(Role role, String name) {
        var u =
                users.saveAndFlush(
                        User.passwordUser(
                                "s3." + UUID.randomUUID(),
                                null,
                                name,
                                "unused-test-hash",
                                Set.of(role)));
        fixtureUsers.add(u.getId());
        tokens.put(
                u.getId(),
                completion.complete(u.getId(), u.getAuthorizationVersion()).accessToken());
        return u.getId();
    }

    void as(long id) {
        SecurityContextHolder.getContext()
                .setAuthentication(converter.convert(decoder.decode(tokens.get(id))));
    }

    void clean() {
        for (String table :
                List.of(
                        "training_assignment_notices",
                        "training_program_enrollments",
                        "training_program_skills",
                        "training_programs")) jdbc.update("DELETE FROM " + table);
    }

    long create(String name, long responsible, List<Long> assignees) {
        as(manager);
        return training.create(
                        new ProgramInput(
                                name,
                                "Coffee practice",
                                LocalDate.of(2026, 12, 20),
                                responsible,
                                List.of(skill, secondSkill),
                                assignees,
                                null))
                .id();
    }

    @BeforeEach
    void setup() {
        clean();
        manager = user(Role.MANAGER, "S3 Manager");
        trainer = user(Role.TRAINER, "S3 Trainer A");
        otherTrainer = user(Role.TRAINER, "S3 Trainer B");
        barista = user(Role.BARISTA, "S3 Own Barista");
        peer = user(Role.BARISTA, "S3 Peer Private Name");
        admin = user(Role.ADMIN, "S3 Admin");
        as(trainer);
        var group = competencies.createGroup(new GroupInput("S3 " + UUID.randomUUID(), "", null));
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
                                        "Extraction",
                                        "ONE_TO_FIVE",
                                        List.of(new CriterionInput(null, "Accuracy", "")),
                                        null))
                        .id();
        a = create("Espresso 100%_!", trainer, List.of(barista, peer));
        b = create("Private Other Trainer", otherTrainer, List.of(peer));
        c = create("Second Own Assignment", trainer, List.of(barista));
        jdbc.update("UPDATE training_programs SET created_by_id=? WHERE id=?", trainer, b);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
        clean();
        users.deleteAllById(fixtureUsers);
    }

    JsonNode getAs(String path, Long actor, int expected) throws Exception {
        SecurityContextHolder.clearContext();
        String[] parts = path.split("\\?", 2);
        var req = get("/api" + parts[0]).contextPath("/api").servletPath(parts[0]);
        if (actor != null) req.header("Authorization", "Bearer " + tokens.get(actor));
        if (parts.length > 1)
            for (String arg : parts[1].split("&")) {
                var pair = arg.split("=", 2);
                req.param(
                        pair[0],
                        java.net.URLDecoder.decode(
                                pair.length > 1 ? pair[1] : "",
                                java.nio.charset.StandardCharsets.UTF_8));
            }
        var res = mvc.perform(req).andReturn();
        assertThat(res.getResponse().getStatus())
                .as(res.getResponse().getContentAsString())
                .isEqualTo(expected);
        return json.readTree(res.getResponse().getContentAsString());
    }

    JsonNode data(String path, long actor) throws Exception {
        return getAs(path, actor, 200).path("data");
    }

    @Test
    void managerAndTrainerListsScopeBeforeCountSearchAndProjection() throws Exception {
        var all = data("/training-programs?size=1", manager);
        assertThat(all.path("totalElements").asInt()).isEqualTo(3);
        assertThat(all.path("totalPages").asInt()).isEqualTo(3);
        assertThat(all.path("items").get(0).path("id").asLong()).isEqualTo(a);
        var mine = data("/training-programs", trainer);
        assertThat(mine.path("totalElements").asInt()).isEqualTo(2);
        assertThat(mine.path("items").findValuesAsText("id"))
                .contains(String.valueOf(a), String.valueOf(c))
                .doesNotContain(String.valueOf(b));
        assertThat(data("/training-programs?search=Private", trainer).path("totalElements").asInt())
                .isZero();
        assertThat(
                        data("/training-programs", otherTrainer)
                                .path("items")
                                .get(0)
                                .path("id")
                                .asLong())
                .isEqualTo(b);
        var next = data("/training-programs?size=1&page=1", trainer);
        assertThat(next.path("items").get(0).path("id").asLong()).isEqualTo(c);
        var outside = data("/training-programs?size=1&page=9", trainer);
        assertThat(outside.path("items").isEmpty()).isTrue();
        assertThat(outside.path("totalElements").asInt()).isEqualTo(2);
    }

    @Test
    void literalSearchBoundsEmptyAndInvalidIdsFailSafely() throws Exception {
        for (String query : List.of("%25", "_", "!", "Coffee"))
            assertThat(
                            data("/training-programs?search=" + query, manager)
                                    .path("totalElements")
                                    .asInt())
                    .isEqualTo(query.equals("Coffee") ? 3 : 1);
        assertThat(data("/training-programs?search=unmatched", manager).path("items").isEmpty())
                .isTrue();
        for (String query :
                List.of(
                        "page=-1",
                        "size=0",
                        "size=101",
                        "page=2147483647&size=100",
                        "search=" + "x".repeat(255),
                        "page=wrong")) getAs("/training-programs?" + query, manager, 400);
        getAs("/training-programs/0", manager, 400);
        getAs("/training-programs/9223372036854775808", manager, 400);
        getAs("/training-programs/not-a-number", manager, 403);
    }

    @Test
    void managementDetailsUseCurrentProvidersAndRetainUnavailableAssignments() throws Exception {
        jdbc.update(
                "UPDATE users SET status='LOCKED',authorization_version=authorization_version+1 WHERE id=?",
                peer);
        jdbc.update("UPDATE competency_skills SET name='Current Dosing' WHERE id=?", skill);
        var view = data("/training-programs/" + a, manager);
        assertThat(view.path("createdBy").path("id").asLong()).isEqualTo(manager);
        assertThat(view.path("assignedTrainer").path("id").asLong()).isEqualTo(trainer);
        assertThat(view.path("baristas").size()).isEqualTo(2);
        assertThat(view.path("assignedBaristaCount").asInt()).isEqualTo(2);
        assertThat(view.path("skills").findValuesAsText("name")).contains("Current Dosing");
        var retained = view.path("baristas").get(1);
        assertThat(retained.path("userId").asLong()).isEqualTo(peer);
        assertThat(retained.path("available").asBoolean()).isFalse();
        assertThat(retained.path("email").isNull()).isTrue();
        assertThat(view.toString())
                .doesNotContain(
                        "password",
                        "authorizationVersion",
                        "hibernateLazyInitializer",
                        "onboardingStatus");
        var inaccessible = getAs("/training-programs/" + b, trainer, 404);
        var missing = getAs("/training-programs/9223372036854775807", trainer, 404);
        assertThat(inaccessible.path("code")).isEqualTo(missing.path("code"));
        assertThat(inaccessible.path("message")).isEqualTo(missing.path("message"));
    }

    @Test
    void activeAssociationCountsExcludeRetiredRowsWithoutDiscardingHistory() throws Exception {
        jdbc.update(
                "UPDATE training_program_skills SET removed_at=linked_at WHERE program_id=? AND skill_id=?",
                a,
                secondSkill);
        jdbc.update(
                "UPDATE training_program_enrollments SET removed_at=assigned_at WHERE program_id=? AND barista_id=?",
                a,
                peer);
        var view = data("/training-programs/" + a, trainer);
        assertThat(view.path("skills").size()).isEqualTo(1);
        assertThat(view.path("baristas").size()).isEqualTo(1);
        var row = data("/training-programs?search=100", manager).path("items").get(0);
        assertThat(row.path("competencyCount").asInt()).isEqualTo(1);
        assertThat(row.path("assignedBaristaCount").asInt()).isEqualTo(1);
        assertThat(
                        jdbc.queryForObject(
                                "SELECT count(*) FROM training_program_enrollments WHERE program_id=?",
                                Integer.class,
                                a))
                .isEqualTo(2);
    }

    @Test
    void baristaReadsOnlyOwnActiveProgramsAndDedicatedSafeDetails() throws Exception {
        var list = data("/training/my-programs?size=1", barista);
        assertThat(list.path("totalElements").asInt()).isEqualTo(2);
        var detail = data("/training/my-programs/" + a, barista);
        assertThat(detail.path("skills").size()).isEqualTo(2);
        assertThat(detail.path("assignment").path("enrollmentId").asLong()).isPositive();
        for (JsonNode projection : List.of(list.path("items").get(0), detail))
            assertThat(projection.toString())
                    .doesNotContain(
                            "baristas",
                            "S3 Peer Private Name",
                            "createdBy",
                            "canEdit",
                            "canReassignTrainer",
                            "referenced",
                            "version",
                            "assignedBaristaCount");
        getAs("/training/my-programs/" + b, barista, 404);
        getAs("/training/my-programs?baristaId=" + peer, barista, 400);
        getAs("/training/my-programs/" + a + "?userId=" + peer, barista, 400);
        jdbc.update(
                "UPDATE training_program_enrollments SET removed_at=assigned_at WHERE program_id=? AND barista_id=?",
                a,
                barista);
        getAs("/training/my-programs/" + a, barista, 404);
        assertThat(data("/training/my-programs", barista).path("totalElements").asInt())
                .isEqualTo(1);
        assertThat(data("/training/my-programs?page=100", barista).path("totalElements").asInt())
                .isEqualTo(1);
    }

    @Test
    void noticeRecipientOrderPaginationAndImmutableActivationTime() throws Exception {
        var initial = data("/training/assignment-notices?size=1", barista);
        assertThat(initial.path("totalElements").asInt()).isEqualTo(2);
        assertThat(initial.path("totalPages").asInt()).isEqualTo(2);
        assertThat(initial.path("items").get(0).path("programId").asLong()).isEqualTo(c);
        var old = data("/training/assignment-notices?size=1&page=1", barista).path("items").get(0);
        assertThat(old.path("programId").asLong()).isEqualTo(a);
        String oldTime = old.path("assignedAt").asText();
        jdbc.update(
                "UPDATE training_program_enrollments SET removed_at=assigned_at WHERE program_id=? AND barista_id=?",
                a,
                barista);
        assertThat(
                        data("/training/assignment-notices?size=1&page=1", barista)
                                .path("items")
                                .get(0)
                                .path("assignmentActive")
                                .asBoolean())
                .isFalse();
        var tx = new TransactionTemplate(transactions);
        tx.executeWithoutResult(
                status -> {
                    var program = programs.findById(a).orElseThrow();
                    var enrollment = program.enroll(barista, manager, Instant.now().plusSeconds(5));
                    programs.flush();
                    noticeRows.saveAndFlush(
                            new edu.hcmute.brewskill.training.entity.AssignmentNotice(enrollment));
                });
        var history = data("/training/assignment-notices", barista);
        assertThat(history.path("totalElements").asInt()).isEqualTo(3);
        assertThat(history.path("items").get(0).path("enrollmentActivationVersion").asLong())
                .isEqualTo(1);
        assertThat(history.path("items").get(0).path("assignmentActive").asBoolean()).isTrue();
        var historic = history.path("items").get(2);
        assertThat(historic.path("id")).isEqualTo(old.path("id"));
        assertThat(historic.path("assignedAt").asText()).isEqualTo(oldTime);
        assertThat(historic.path("assignmentActive").asBoolean()).isFalse();
        assertThat(data("/training/assignment-notices", peer).path("totalElements").asInt())
                .isEqualTo(2);
        var outside = data("/training/assignment-notices?page=9&size=1", barista);
        assertThat(outside.path("items").isEmpty()).isTrue();
        assertThat(outside.path("totalElements").asInt()).isEqualTo(3);
        getAs("/training/assignment-notices?recipientId=" + peer, barista, 400);
        getAs("/training/assignment-notices?size=101", barista, 400);
    }

    @Test
    void exactRoleMatrixAndStillUnfinishedWritesRemainDenied() throws Exception {
        for (long actor : List.of(admin, barista)) {
            getAs("/training-programs", actor, 403);
            getAs("/training-programs/" + a, actor, 403);
        }
        for (long actor : List.of(admin, manager, trainer))
            for (String path :
                    List.of(
                            "/training/my-programs",
                            "/training/my-programs/" + a,
                            "/training/assignment-notices")) getAs(path, actor, 403);
        getAs("/training-programs", null, 401);
        getAs("/training/my-programs", null, 401);
        getAs("/training-programs/assignment-options/trainers", trainer, 403);
        getAs("/training-programs/assignment-options/trainers", manager, 200);
        getAs("/users", manager, 403);
        getAs("/users", trainer, 403);
        for (String method : List.of("PUT", "DELETE", "POST")) {
            var req =
                    org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request(
                                    org.springframework.http.HttpMethod.valueOf(method),
                                    "/api/training-programs/" + a)
                            .contextPath("/api")
                            .servletPath("/training-programs/" + a)
                            .header("Authorization", "Bearer " + tokens.get(manager));
            assertThat(mvc.perform(req).andReturn().getResponse().getStatus())
                    .isEqualTo(method.equals("PUT") ? 400 : 403);
        }
    }

    @Test
    void revokedActorFailsHttpAndDirectServiceReadRevalidation() throws Exception {
        as(trainer);
        jdbc.update(
                "UPDATE users SET authorization_version=authorization_version+1 WHERE id=?",
                trainer);
        assertThatThrownBy(() -> training.list("", 0, 50))
                .isInstanceOf(AuthenticationFailure.class)
                .hasMessageContaining("changed");
        getAs("/training-programs", trainer, 401);
        jdbc.update(
                "UPDATE users SET status='LOCKED',authorization_version=authorization_version+1 WHERE id=?",
                barista);
        getAs("/training/my-programs", barista, 401);
        getAs("/training/assignment-notices", barista, 401);
        as(admin);
        assertThatThrownBy(() -> training.get(a)).isInstanceOf(TrainingFailure.class);
        assertThatThrownBy(() -> participation.readMyProgram(a))
                .isInstanceOf(TrainingFailure.class);
    }

    @Test
    void readsDoNotWriteProtectOrAcquireWriteLocks() throws Exception {
        var before = databaseState();
        try (var connection = Objects.requireNonNull(jdbc.getDataSource()).getConnection()) {
            connection.setAutoCommit(false);
            try (var statement = connection.createStatement()) {
                statement.execute("SELECT id FROM training_programs WHERE id=" + a + " FOR UPDATE");
                statement.execute(
                        "SELECT id FROM users WHERE id IN ("
                                + trainer
                                + ","
                                + barista
                                + ") FOR UPDATE");
                statement.execute(
                        "SELECT id FROM competency_skills WHERE id=" + skill + " FOR UPDATE");
            }
            long start = System.nanoTime();
            for (int i = 0; i < 2; i++) {
                data("/training-programs", manager);
                data("/training-programs/" + a, trainer);
                data("/training/my-programs", barista);
                data("/training/my-programs/" + a, barista);
                data("/training/assignment-notices", barista);
            }
            assertThat(Duration.ofNanos(System.nanoTime() - start))
                    .isLessThan(Duration.ofSeconds(5));
            connection.rollback();
        }
        assertThat(databaseState()).isEqualTo(before);
    }

    List<Map<String, Object>> databaseState() {
        return jdbc.queryForList(
                "SELECT 'program' kind,id,version,updated_at::text stamp,downstream_referenced::text flag FROM training_programs UNION ALL SELECT 'enrollment',id,activation_version,assigned_at::text,downstream_referenced::text FROM training_program_enrollments UNION ALL SELECT 'skill',id,0,linked_at::text,downstream_referenced::text FROM training_program_skills UNION ALL SELECT 'notice',id,activation_version,created_at::text,recipient_id::text FROM training_assignment_notices ORDER BY kind,id");
    }

    @Test
    void batchProviderReadsJoinSnapshotAndKeepUnavailableDisplayReferences() throws Exception {
        as(manager);
        assertThatThrownBy(() -> accounts.readReferences(List.of(peer)))
                .isInstanceOf(
                        org.springframework.transaction.IllegalTransactionStateException.class);
        var tx = new TransactionTemplate(transactions);
        tx.setReadOnly(true);
        tx.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);
        tx.executeWithoutResult(
                status -> {
                    assertThat(TransactionSynchronizationManager.isCurrentTransactionReadOnly())
                            .isTrue();
                    assertThat(accounts.readReferences(List.of(peer)).get(peer).eligible())
                            .isTrue();
                    assertThat(skills.readReferences(List.of(skill)).get(0).name())
                            .isEqualTo("Dosing");
                    try (var connection =
                                    Objects.requireNonNull(jdbc.getDataSource()).getConnection();
                            var statement = connection.createStatement()) {
                        statement.executeUpdate(
                                "UPDATE users SET status='LOCKED',authorization_version=authorization_version+1 WHERE id="
                                        + peer);
                        statement.executeUpdate(
                                "UPDATE competency_skills SET name='New external label' WHERE id="
                                        + skill);
                    } catch (java.sql.SQLException failure) {
                        throw new AssertionError(failure);
                    }
                    assertThat(accounts.readReferences(List.of(peer)).get(peer).eligible())
                            .isTrue();
                    assertThat(skills.readReferences(List.of(skill)).get(0).name())
                            .isEqualTo("Dosing");
                });
        tx.executeWithoutResult(
                status -> {
                    assertThat(accounts.readReferences(List.of(peer)).get(peer).eligible())
                            .isFalse();
                    assertThat(skills.readReferences(List.of(skill)).get(0).name())
                            .isEqualTo("New external label");
                });
    }

    @Test
    void listingQueryCountIsBoundedAsPageGrows() {
        for (int i = 0; i < 12; i++) create("Batch " + i, trainer, List.of(barista));
        as(manager);
        var statistics = entityManagers.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        try {
            statistics.clear();
            training.list("", 0, 1);
            long small = statistics.getPrepareStatementCount();
            statistics.clear();
            var page = training.list("", 0, 100);
            long large = statistics.getPrepareStatementCount();
            assertThat(page.totalElements()).isEqualTo(15);
            assertThat(page.items()).hasSize(15);
            assertThat(large).isLessThanOrEqualTo(small + 1);
            assertThat(large).isLessThanOrEqualTo(6);
        } finally {
            statistics.setStatisticsEnabled(false);
        }
    }
}
