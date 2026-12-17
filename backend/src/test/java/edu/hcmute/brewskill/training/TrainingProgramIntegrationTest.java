package edu.hcmute.brewskill.training;

import static org.assertj.core.api.Assertions.*;

import edu.hcmute.brewskill.competency.dto.*;
import edu.hcmute.brewskill.competency.service.*;
import edu.hcmute.brewskill.identity.IdentityTestInitializer;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.security.IdentityJwtAuthenticationConverter;
import edu.hcmute.brewskill.identity.service.*;
import edu.hcmute.brewskill.training.dao.*;
import edu.hcmute.brewskill.training.dto.*;
import edu.hcmute.brewskill.training.entity.*;
import edu.hcmute.brewskill.training.service.*;
import jakarta.persistence.EntityManager;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.*;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class TrainingProgramIntegrationTest {
    private final String fixtureName = "Training test " + UUID.randomUUID();

    @Autowired JdbcTemplate jdbc;
    @Autowired UserRepository users;
    @Autowired AuthenticationCompletion completion;
    @Autowired IdentityJwtAuthenticationConverter converter;
    @Autowired JwtDecoder decoder;

    @org.springframework.test.context.bean.override.mockito.MockitoSpyBean
    TrainingIdentityCatalog accounts;

    @Autowired TrainingSkillCatalog skills;
    @Autowired CompetencyService competencies;
    @Autowired TrainingProgramRepository programs;
    @Autowired AssignmentNoticeRepository notices;
    @Autowired TrainingProgramService service;
    @Autowired TrainingParticipationFacade participation;
    @Autowired PlatformTransactionManager manager;
    @Autowired EntityManager entities;
    long trainer, barista, secondBarista, skill, secondSkill, programId;

    <T> T tx(Supplier<T> work) {
        return new TransactionTemplate(manager).execute(s -> work.get());
    }

    long user(Role role) {
        return users.saveAndFlush(
                        User.passwordUser(
                                "uc03." + UUID.randomUUID(),
                                null,
                                fixtureName,
                                "unused-test-hash",
                                Set.of(role)))
                .getId();
    }

    void as(long id) {
        var user = users.findById(id).orElseThrow();
        var token = completion.complete(id, user.getAuthorizationVersion()).accessToken();
        SecurityContextHolder.getContext()
                .setAuthentication(converter.convert(decoder.decode(token)));
    }

    void clearTraining() {
        jdbc.update("DELETE FROM training_assignment_notices");
        jdbc.update("DELETE FROM training_program_enrollments");
        jdbc.update("DELETE FROM training_program_skills");
        jdbc.update("DELETE FROM training_programs");
    }

    @BeforeEach
    void setup() {
        clearTraining();
        trainer = user(Role.TRAINER);
        barista = user(Role.BARISTA);
        secondBarista = user(Role.BARISTA);
        as(trainer);
        var group = competencies.createGroup(new GroupInput("UC03 " + UUID.randomUUID(), "", null));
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
        programId =
                tx(
                        () -> {
                            var p =
                                    new TrainingProgram(
                                            " Program ",
                                            null,
                                            LocalDate.of(2000, 1, 1),
                                            trainer,
                                            trainer,
                                            Instant.now());
                            p.linkSkill(skill, Instant.now());
                            p.linkSkill(secondSkill, Instant.now());
                            p.enroll(barista, trainer, Instant.now());
                            p.enroll(secondBarista, trainer, Instant.now());
                            return programs.saveAndFlush(p).getId();
                        });
    }

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
        clearTraining();
    }

    ProgramInput input(Long responsible, List<Long> baristas) {
        return new ProgramInput(
                "P", null, LocalDate.of(1999, 1, 1), responsible, List.of(skill), baristas, null);
    }

    @Test
    void realProvidersValidateNewAssignmentsWithoutSavingProgramOrChangingAssessmentProtection() {
        long count = programs.count();
        assertThat(tx(() -> service.validateNewAssignments(input(null, List.of(barista)))))
                .isEqualTo(trainer);
        assertThat(programs.count()).isEqualTo(count);
        assertThat(tx(() -> skills.resolveAndLock(List.of(skill))))
                .singleElement()
                .satisfies(ref -> assertThat(ref.groupId()).isPositive());
        assertThat(
                        jdbc.queryForObject(
                                "SELECT assessment_protected FROM competency_skills WHERE id=?",
                                Boolean.class,
                                skill))
                .isFalse();
        long managerId = user(Role.MANAGER);
        as(managerId);
        assertThat(tx(() -> service.validateNewAssignments(input(trainer, List.of(barista)))))
                .isEqualTo(trainer);
        assertThatThrownBy(
                        () ->
                                tx(
                                        () ->
                                                service.validateNewAssignments(
                                                        input(null, List.of(barista)))))
                .hasMessage("Please select a responsible Trainer.");
    }

    @Test
    void selectorsAreMinimalScopedAndLiteralSearchDoesNotExposeAdminDirectory() {
        assertThat(accounts.eligibleUsers(Role.BARISTA, fixtureName, 0, 100))
                .anySatisfy(
                        ref -> {
                            assertThat(ref.id()).isEqualTo(barista);
                            assertThat(ref.email()).isNull();
                        });
        assertThat(accounts.eligibleUsers(Role.BARISTA, "%", 0, 50)).isEmpty();
        assertThatThrownBy(() -> accounts.eligibleUsers(Role.TRAINER, "", 0, 50))
                .isInstanceOf(AuthenticationFailure.class);
        as(user(Role.MANAGER));
        assertThat(accounts.eligibleUsers(Role.TRAINER, fixtureName, 0, 50))
                .extracting(ref -> ref.id())
                .containsExactly(trainer);
        assertThatThrownBy(() -> accounts.eligibleUsers(Role.ADMIN, "", 0, 50))
                .isInstanceOf(AuthenticationFailure.class);
        assertThatThrownBy(() -> accounts.eligibleUsers(Role.BARISTA, "", -1, 50))
                .isInstanceOf(AuthenticationFailure.class);
    }

    @ParameterizedTest
    @EnumSource(
            value = Role.class,
            names = {"BARISTA", "ADMIN"})
    void unauthorizedManagementRolesAreDeniedByService(Role role) {
        as(user(role));
        assertThatThrownBy(
                        () ->
                                tx(
                                        () -> {
                                            service.requireManagementScope(programId, 0);
                                            return null;
                                        }))
                .isInstanceOf(TrainingFailure.class);
        assertThatThrownBy(
                        () ->
                                tx(
                                        () ->
                                                service.validateNewAssignments(
                                                        input(trainer, List.of(barista)))))
                .isInstanceOf(TrainingFailure.class);
    }

    @Test
    void transactionIsMandatoryAndAnonymousCallsFailClosed() {
        assertThatThrownBy(() -> accounts.lockReferences(List.of(barista)))
                .isInstanceOf(
                        org.springframework.transaction.IllegalTransactionStateException.class);
        assertThatThrownBy(() -> skills.resolveAndLock(List.of(skill)))
                .isInstanceOf(
                        org.springframework.transaction.IllegalTransactionStateException.class);
        assertThatThrownBy(() -> service.requireManagementScope(programId, 0))
                .isInstanceOf(
                        org.springframework.transaction.IllegalTransactionStateException.class);
        SecurityContextHolder.clearContext();
        assertThatThrownBy(() -> tx(() -> accounts.lockReferences(List.of(barista))))
                .isInstanceOf(AuthenticationFailure.class);
    }

    @Test
    void newAssignmentsRejectWrongRolesAndUnavailableOrIncompleteUsers() {
        assertThatThrownBy(
                        () ->
                                tx(
                                        () ->
                                                service.validateNewAssignments(
                                                        input(trainer, List.of(trainer)))))
                .isInstanceOf(RuntimeException.class);
        assertThatThrownBy(
                        () ->
                                tx(
                                        () ->
                                                service.validateNewAssignments(
                                                        input(
                                                                user(Role.TRAINER),
                                                                List.of(barista)))))
                .isInstanceOf(TrainingFailure.class);
        for (String status : List.of("LOCKED", "INACTIVE")) {
            jdbc.update(
                    "UPDATE users SET status=?,authorization_version=authorization_version+1 WHERE id=?",
                    status,
                    barista);
            assertThat(accounts.eligibleUsers(Role.BARISTA, fixtureName, 0, 100))
                    .extracting(ref -> ref.id())
                    .containsExactly(secondBarista);
            assertThatThrownBy(
                            () ->
                                    tx(
                                            () ->
                                                    service.validateNewAssignments(
                                                            input(trainer, List.of(barista)))))
                    .isInstanceOf(TrainingFailure.class);
        }
        long incomplete =
                users.saveAndFlush(
                                User.publicRegistration(
                                        "uc03." + UUID.randomUUID(),
                                        null,
                                        "Incomplete",
                                        "unused-test-hash"))
                        .getId();
        assertThatThrownBy(
                        () ->
                                tx(
                                        () ->
                                                service.validateNewAssignments(
                                                        input(trainer, List.of(incomplete)))))
                .isInstanceOf(TrainingFailure.class);
    }

    @Test
    void actorIsRevalidatedAfterNativeLockEvenWhenManagedIdentityIsCached() {
        assertThatThrownBy(
                        () ->
                                tx(
                                        () -> {
                                            users.findById(trainer).orElseThrow();
                                            jdbc.update(
                                                    "UPDATE users SET status='LOCKED',authorization_version=authorization_version+1 WHERE id=?",
                                                    trainer);
                                            accounts.lockReferences(List.of(barista));
                                            return null;
                                        }))
                .isInstanceOf(AuthenticationFailure.class);
    }

    @Test
    void missingDuplicateAndDeletedSkillReferencesFailWithoutAssessmentSideEffects() {
        for (var ids : List.of(List.of(-1L), List.of(skill, skill), List.of(Long.MAX_VALUE)))
            assertThatThrownBy(() -> tx(() -> skills.resolveAndLock(ids)))
                    .isInstanceOf(CompetencyFailure.class);
        long disposable =
                competencies
                        .createSkill(
                                competencies.createGroup(new GroupInput("Delete", "", null)).id(),
                                new SkillInput(
                                        "Unused",
                                        "ONE_TO_FIVE",
                                        List.of(new CriterionInput(null, "C", "")),
                                        null))
                        .id();
        competencies.deleteSkill(disposable, 0);
        assertThatThrownBy(() -> tx(() -> skills.resolveAndLock(List.of(disposable))))
                .isInstanceOf(CompetencyFailure.class);
    }

    @Test
    void managerAndAssignedTrainerScopesRejectOtherTrainerAndStaleEdits() {
        tx(
                () -> {
                    service.requireManagementScope(programId, 0);
                    return null;
                });
        as(user(Role.TRAINER));
        assertThatThrownBy(
                        () ->
                                tx(
                                        () -> {
                                            service.requireManagementScope(programId, 0);
                                            return null;
                                        }))
                .isInstanceOf(TrainingFailure.class);
        as(user(Role.MANAGER));
        tx(
                () -> {
                    service.requireManagementScope(programId, 0);
                    return null;
                });
        assertThatThrownBy(
                        () ->
                                tx(
                                        () -> {
                                            service.requireManagementScope(programId, 1);
                                            return null;
                                        }))
                .extracting("code")
                .isEqualTo("STALE_VERSION");
    }

    @Test
    void associationOnlyEditsAdvanceOrmVersionAndStableIdsSurviveRetirementAndReactivation() {
        var original =
                tx(
                        () -> {
                            var p = programs.findById(programId).orElseThrow();
                            return List.of(
                                    p.getSkills().stream()
                                            .filter(e -> e.getSkillId().equals(skill))
                                            .findFirst()
                                            .orElseThrow()
                                            .getId(),
                                    p.getEnrollments().stream()
                                            .filter(e -> e.getBaristaId().equals(barista))
                                            .findFirst()
                                            .orElseThrow()
                                            .getId());
                        });
        tx(
                () -> {
                    var p = programs.findById(programId).orElseThrow();
                    p.retireSkill(skill, Instant.now());
                    p.retireEnrollment(barista, Instant.now());
                    programs.flush();
                    assertThat(p.getVersion()).isEqualTo(1);
                    return null;
                });
        tx(
                () -> {
                    var p = programs.findById(programId).orElseThrow();
                    var s = p.linkSkill(skill, Instant.now());
                    var e = p.enroll(barista, trainer, Instant.now());
                    programs.flush();
                    assertThat(s.getId()).isEqualTo(original.get(0));
                    assertThat(e.getId()).isEqualTo(original.get(1));
                    assertThat(e.getActivationVersion()).isEqualTo(1);
                    assertThat(p.getVersion()).isEqualTo(2);
                    assertThat(p.getCreatedById()).isEqualTo(trainer);
                    return null;
                });
        assertThatThrownBy(
                        () ->
                                tx(
                                        () -> {
                                            service.requireManagementScope(programId, 0);
                                            return null;
                                        }))
                .extracting("code")
                .isEqualTo("STALE_VERSION");
    }

    @Test
    void noticeActivationHistoryAndUniquenessArePersistedWithoutAutomaticBusinessWrites() {
        long first =
                tx(
                        () -> {
                            var p = programs.findById(programId).orElseThrow();
                            return notices.saveAndFlush(
                                            new AssignmentNotice(
                                                    p.getEnrollments().stream()
                                                            .filter(
                                                                    e ->
                                                                            e.getBaristaId()
                                                                                    .equals(
                                                                                            barista))
                                                            .findFirst()
                                                            .orElseThrow()))
                                    .getId();
                        });
        Instant firstTime = notices.findById(first).orElseThrow().getCreatedAt();
        tx(
                () -> {
                    var p = programs.findById(programId).orElseThrow();
                    p.retireEnrollment(barista, Instant.now());
                    programs.flush();
                    assertThat(
                                    notices.findById(first)
                                            .orElseThrow()
                                            .isAssignmentActive(
                                                    p,
                                                    p.getEnrollments().stream()
                                                            .filter(
                                                                    e ->
                                                                            e.getBaristaId()
                                                                                    .equals(
                                                                                            barista))
                                                            .findFirst()
                                                            .orElseThrow()))
                            .isFalse();
                    return null;
                });
        tx(
                () -> {
                    var p = programs.findById(programId).orElseThrow();
                    var e = p.enroll(barista, trainer, Instant.now());
                    programs.flush();
                    var old = notices.findById(first).orElseThrow();
                    assertThat(old.isAssignmentActive(p, e)).isFalse();
                    assertThat(old.getCreatedAt()).isEqualTo(firstTime);
                    var current = notices.saveAndFlush(new AssignmentNotice(e));
                    assertThat(current.isAssignmentActive(p, e)).isTrue();
                    assertThat(current.getActivationVersion()).isEqualTo(1);
                    return null;
                });
        assertThatThrownBy(
                        () ->
                                tx(
                                        () -> {
                                            var p = programs.findById(programId).orElseThrow();
                                            return notices.saveAndFlush(
                                                    new AssignmentNotice(
                                                            p.getEnrollments().stream()
                                                                    .filter(
                                                                            e ->
                                                                                    e.getBaristaId()
                                                                                            .equals(
                                                                                                    barista))
                                                                    .findFirst()
                                                                    .orElseThrow()));
                                        }))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        assertThat(
                        notices.findByRecipientIdOrderByCreatedAtDescIdDesc(
                                secondBarista,
                                org.springframework.data.domain.PageRequest.of(0, 50)))
                .isEmpty();
    }

    @Test
    void protectionIsAtomicIdempotentAndAllowsHistoricalAssessmentOfLockedBarista() {
        as(barista);
        var scope = tx(() -> participation.requireSubmissionScope(programId, skill));
        assertThat(scope.programVersion()).isEqualTo(1);
        assertThat(
                        tx(() -> participation.requireSubmissionScope(programId, skill))
                                .programVersion())
                .isEqualTo(1);
        jdbc.update(
                "UPDATE users SET status='LOCKED',authorization_version=authorization_version+1 WHERE id=?",
                barista);
        assertThatThrownBy(() -> tx(() -> participation.requireSubmissionScope(programId, skill)))
                .isInstanceOf(AuthenticationFailure.class);
        as(trainer);
        assertThat(
                        tx(() ->
                                        participation.requireAssessmentScope(
                                                programId,
                                                scope.programSkillId(),
                                                scope.enrollmentId(),
                                                scope.enrollmentActivationVersion()))
                                .baristaId())
                .isEqualTo(barista);
        assertThatThrownBy(
                        () ->
                                tx(
                                        () ->
                                                participation.requireAssessmentScope(
                                                        programId,
                                                        scope.programSkillId(),
                                                        scope.enrollmentId(),
                                                        1)))
                .isInstanceOf(TrainingFailure.class);
        assertThatThrownBy(
                        () ->
                                tx(
                                        () -> {
                                            programs.findById(programId)
                                                    .orElseThrow()
                                                    .retireEnrollment(barista, Instant.now());
                                            return null;
                                        }))
                .extracting("code")
                .isEqualTo("ASSOCIATION_IN_USE");
        assertThatThrownBy(
                        () ->
                                tx(
                                        () -> {
                                            programs.findById(programId)
                                                    .orElseThrow()
                                                    .retireSkill(skill, Instant.now());
                                            return null;
                                        }))
                .extracting("code")
                .isEqualTo("ASSOCIATION_IN_USE");
    }

    @Test
    void failedConsumerTransactionRollsBackProtectionVersionAndAllRows() {
        as(barista);
        assertThatThrownBy(
                        () ->
                                tx(
                                        () -> {
                                            participation.requireSubmissionScope(programId, skill);
                                            throw new IllegalStateException(
                                                    "Synthetic consumer rollback");
                                        }))
                .hasMessage("Synthetic consumer rollback");
        assertThat(
                        jdbc.queryForObject(
                                "SELECT downstream_referenced FROM training_programs WHERE id=?",
                                Boolean.class,
                                programId))
                .isFalse();
        assertThat(
                        jdbc.queryForObject(
                                "SELECT version FROM training_programs WHERE id=?",
                                Long.class,
                                programId))
                .isZero();
        as(trainer);
        long before = programs.count();
        assertThatThrownBy(
                        () ->
                                tx(
                                        () -> {
                                            var p =
                                                    new TrainingProgram(
                                                            "Rollback",
                                                            "",
                                                            LocalDate.now(),
                                                            trainer,
                                                            trainer,
                                                            Instant.now());
                                            p.linkSkill(skill, Instant.now());
                                            p.enroll(barista, trainer, Instant.now());
                                            programs.saveAndFlush(p);
                                            notices.saveAndFlush(
                                                    new AssignmentNotice(
                                                            p.getEnrollments().stream()
                                                                    .filter(
                                                                            e ->
                                                                                    e.getBaristaId()
                                                                                            .equals(
                                                                                                    barista))
                                                                    .findFirst()
                                                                    .orElseThrow()));
                                            throw new IllegalStateException(
                                                    "Fail after notice insert");
                                        }))
                .hasMessage("Fail after notice insert");
        assertThat(programs.count()).isEqualTo(before);
        assertThat(notices.count()).isZero();
    }

    @Test
    void databaseRejectsOrphansDuplicatesAndInvalidRowsAndRestrictsSkillDeletion() {
        assertThatThrownBy(
                        () ->
                                jdbc.update(
                                        "UPDATE training_programs SET name='' WHERE id=?",
                                        programId))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        assertThatThrownBy(
                        () ->
                                jdbc.update(
                                        "UPDATE training_programs SET status='INVALID_STATE' WHERE id=?",
                                        programId))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        assertThatThrownBy(
                        () ->
                                jdbc.update(
                                        "UPDATE training_programs SET assigned_trainer_id=9223372036854775807 WHERE id=?",
                                        programId))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        assertThatThrownBy(
                        () ->
                                jdbc.update(
                                        "INSERT INTO training_program_skills(program_id,skill_id,linked_at) VALUES (?,?,now())",
                                        programId,
                                        skill))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        assertThatThrownBy(() -> competencies.deleteSkill(skill, 0))
                .isInstanceOf(CompetencyFailure.class);
    }

    @Test
    void boundedIdentityProgramAndSkillLocksRejectConflictsAndReleaseAfterRollback()
            throws Exception {
        try (var connection = Objects.requireNonNull(jdbc.getDataSource()).getConnection()) {
            connection.setAutoCommit(false);
            for (String table : List.of("users", "training_programs", "competency_skills")) {
                long id =
                        table.equals("users")
                                ? trainer
                                : table.equals("training_programs") ? programId : skill;
                try (var statement =
                        connection.prepareStatement(
                                "SELECT id FROM " + table + " WHERE id=? FOR UPDATE")) {
                    statement.setLong(1, id);
                    statement.executeQuery().close();
                }
                long start = System.nanoTime();
                assertThatThrownBy(
                                () ->
                                        tx(
                                                () -> {
                                                    if (table.equals("users"))
                                                        return accounts.lockReferences(
                                                                List.of(barista));
                                                    if (table.equals("competency_skills"))
                                                        return skills.resolveAndLock(
                                                                List.of(skill));
                                                    service.requireManagementScope(programId, 0);
                                                    return null;
                                                }))
                        .isInstanceOf(RuntimeException.class);
                assertThat(Duration.ofNanos(System.nanoTime() - start))
                        .isLessThan(Duration.ofSeconds(5));
                connection.rollback();
            }
        }
        tx(
                () -> {
                    service.requireManagementScope(programId, 0);
                    return null;
                });
    }

    @Test
    void changedDiscoveryIsRejectedAfterActualIdentityLocksBeforeProgramAccess() {
        long replacement = user(Role.TRAINER);
        TrainingIdentityCatalog target =
                org.springframework.test.util.AopTestUtils.getUltimateTargetObject(accounts);
        org.mockito.Mockito.doAnswer(
                        invocation -> {
                            Object actual = invocation.callRealMethod();
                            CompletableFuture.runAsync(
                                            () ->
                                                    jdbc.update(
                                                            "UPDATE training_programs SET assigned_trainer_id=?,version=version+1 WHERE id=?",
                                                            replacement,
                                                            programId))
                                    .get(5, TimeUnit.SECONDS);
                            return actual;
                        })
                .when(target)
                .lockReferences(org.mockito.ArgumentMatchers.anyCollection());
        assertThatThrownBy(
                        () ->
                                tx(
                                        () -> {
                                            service.requireManagementScope(programId, 0);
                                            return null;
                                        }))
                .extracting("code")
                .isEqualTo("ASSIGNMENT_CONFLICT");
        assertThat(
                        jdbc.queryForObject(
                                "SELECT assigned_trainer_id FROM training_programs WHERE id=?",
                                Long.class,
                                programId))
                .isEqualTo(replacement);
    }

    @Test
    void competingAssociationOnlyWritersCannotLoseAnAggregateVersion() throws Exception {
        var ready = new CountDownLatch(2);
        var go = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);
        try {
            var jobs = new ArrayList<Future<Boolean>>();
            for (int i = 0; i < 2; i++) {
                final int branch = i;
                jobs.add(
                        pool.submit(
                                () -> {
                                    try {
                                        tx(
                                                () -> {
                                                    var p =
                                                            programs.findById(programId)
                                                                    .orElseThrow();
                                                    p.getSkills();
                                                    p.getEnrollments();
                                                    ready.countDown();
                                                    await(go);
                                                    if (branch == 0)
                                                        p.retireSkill(skill, Instant.now());
                                                    else p.retireEnrollment(barista, Instant.now());
                                                    programs.flush();
                                                    return null;
                                                });
                                        return true;
                                    } catch (
                                            org.springframework.orm
                                                            .ObjectOptimisticLockingFailureException
                                                    conflict) {
                                        return false;
                                    }
                                }));
            }
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            go.countDown();
            assertThat(
                            List.of(
                                    jobs.get(0).get(10, TimeUnit.SECONDS),
                                    jobs.get(1).get(10, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(true, false);
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT version FROM training_programs WHERE id=?",
                                    Long.class,
                                    programId))
                    .isEqualTo(1);
        } finally {
            go.countDown();
            pool.shutdownNow();
        }
    }

    @Autowired UserManagementService userManagement;

    @Test
    void actualUc08LockConflictsWithTrainingIdentityGuardAndSucceedsAfterRelease()
            throws Exception {
        long admin = user(Role.ADMIN);
        var authenticated = SecurityContextHolder.getContext().getAuthentication();
        var held = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var worker =
                CompletableFuture.runAsync(
                        () -> {
                            SecurityContextHolder.getContext().setAuthentication(authenticated);
                            try {
                                tx(
                                        () -> {
                                            service.requireManagementScope(programId, 0);
                                            held.countDown();
                                            await(release);
                                            return null;
                                        });
                            } finally {
                                SecurityContextHolder.clearContext();
                            }
                        });
        try {
            assertThat(held.await(5, TimeUnit.SECONDS)).isTrue();
            as(admin);
            long version = users.findById(trainer).orElseThrow().getAuthorizationVersion();
            assertThatThrownBy(
                            () ->
                                    userManagement.changeStatus(
                                            trainer, version, "lock", "Training access regression"))
                    .extracting("code")
                    .isEqualTo("ACCOUNT_CONFLICT");
            release.countDown();
            worker.get(10, TimeUnit.SECONDS);
            assertThat(
                            userManagement
                                    .changeStatus(
                                            trainer, version, "lock", "Training access regression")
                                    .status()
                                    .name())
                    .isEqualTo("LOCKED");
        } finally {
            release.countDown();
            worker.get(10, TimeUnit.SECONDS);
        }
    }

    private void await(CountDownLatch latch) {
        try {
            if (!latch.await(10, TimeUnit.SECONDS))
                throw new IllegalStateException("Test lock coordination timed out");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(interrupted);
        }
    }

    @Test
    void databaseNoticeFailureRollsBackNewAggregateAndEveryAssociation() {
        long before = programs.count();
        assertThatThrownBy(
                        () ->
                                tx(
                                        () -> {
                                            var p =
                                                    new TrainingProgram(
                                                            "Notice failure",
                                                            "",
                                                            LocalDate.now(),
                                                            trainer,
                                                            trainer,
                                                            Instant.now());
                                            p.linkSkill(skill, Instant.now());
                                            p.enroll(barista, trainer, Instant.now());
                                            programs.saveAndFlush(p);
                                            var e = p.getEnrollments().get(0);
                                            notices.saveAndFlush(new AssignmentNotice(e));
                                            notices.saveAndFlush(new AssignmentNotice(e));
                                            return null;
                                        }))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        assertThat(programs.count()).isEqualTo(before);
        assertThat(notices.count()).isZero();
    }

    @Test
    void allRowConstraintsAndForeignKeysRejectInvalidMutations() {
        for (String sql :
                List.of(
                        "UPDATE training_programs SET target_date=NULL WHERE id=" + programId,
                        "UPDATE training_programs SET version=-1 WHERE id=" + programId,
                        "UPDATE training_programs SET description=repeat('x',2001) WHERE id="
                                + programId,
                        "UPDATE training_programs SET updated_at=created_at-interval '1 day' WHERE id="
                                + programId,
                        "UPDATE training_program_skills SET skill_id=9223372036854775807 WHERE program_id="
                                + programId,
                        "UPDATE training_program_skills SET program_id=9223372036854775807 WHERE program_id="
                                + programId,
                        "UPDATE training_program_enrollments SET barista_id=9223372036854775807 WHERE program_id="
                                + programId,
                        "UPDATE training_program_enrollments SET assigned_by_id=9223372036854775807 WHERE program_id="
                                + programId,
                        "UPDATE training_program_enrollments SET activation_version=-1 WHERE program_id="
                                + programId,
                        "UPDATE training_program_enrollments SET removed_at=assigned_at-interval '1 day' WHERE program_id="
                                + programId,
                        "INSERT INTO training_program_enrollments(program_id,barista_id,assigned_by_id,assigned_at) VALUES ("
                                + programId
                                + ","
                                + barista
                                + ","
                                + trainer
                                + ",now())",
                        "INSERT INTO training_assignment_notices(enrollment_id,activation_version,recipient_id,created_at) VALUES (9223372036854775807,0,"
                                + barista
                                + ",now())"))
            assertThatThrownBy(() -> jdbc.update(sql))
                    .as(sql)
                    .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }

    @Autowired org.springframework.test.web.servlet.MockMvc mvc;

    @Test
    void completedTrainingListIsAllowedWhileUnfinishedWritesRemainDenied() throws Exception {
        var user = users.findById(trainer).orElseThrow();
        var bearer = completion.complete(trainer, user.getAuthorizationVersion()).accessToken();
        var response =
                mvc.perform(
                                org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                        .get("/api/training-programs")
                                        .contextPath("/api")
                                        .servletPath("/training-programs")
                                        .header("Authorization", "Bearer " + bearer))
                        .andReturn();
        assertThat(response.getResponse().getStatus()).isEqualTo(200);
        for (String method : List.of("PUT", "DELETE")) {
            var denied =
                    mvc.perform(
                                    org.springframework.test.web.servlet.request
                                            .MockMvcRequestBuilders.request(
                                                    org.springframework.http.HttpMethod.valueOf(
                                                            method),
                                                    "/api/training-programs/1")
                                            .contextPath("/api")
                                            .servletPath("/training-programs/1")
                                            .header("Authorization", "Bearer " + bearer))
                            .andReturn();
            assertThat(denied.getResponse().getStatus())
                    .isEqualTo(method.equals("PUT") ? 400 : 403);
        }
    }
}
