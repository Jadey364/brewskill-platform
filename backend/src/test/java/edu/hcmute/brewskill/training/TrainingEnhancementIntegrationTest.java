package edu.hcmute.brewskill.training;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import com.fasterxml.jackson.databind.*;
import edu.hcmute.brewskill.assessment.dto.*;
import edu.hcmute.brewskill.assessment.service.AssessmentService;
import edu.hcmute.brewskill.competency.dto.*;
import edu.hcmute.brewskill.competency.service.CompetencyService;
import edu.hcmute.brewskill.identity.IdentityTestInitializer;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.security.IdentityJwtAuthenticationConverter;
import edu.hcmute.brewskill.identity.service.AuthenticationCompletion;
import edu.hcmute.brewskill.practice.dto.MediaUpload;
import edu.hcmute.brewskill.practice.service.PracticeService;
import edu.hcmute.brewskill.training.dto.*;
import edu.hcmute.brewskill.training.service.*;
import java.io.ByteArrayOutputStream;
import java.time.*;
import java.util.*;
import org.apache.pdfbox.pdmodel.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class TrainingEnhancementIntegrationTest {
    @Autowired TrainingProgramService training;
    @Autowired TrainingParticipationFacade participation;
    @Autowired TrainingMaterialService materials;
    @Autowired TrainingProgressService progress;
    @Autowired PracticeService practice;
    @Autowired AssessmentService assessments;
    @Autowired CompetencyService competencies;
    @Autowired UserRepository users;
    @Autowired AuthenticationCompletion completion;
    @Autowired IdentityJwtAuthenticationConverter converter;
    @Autowired JwtDecoder decoder;
    @Autowired JdbcTemplate jdbc;
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired org.springframework.transaction.PlatformTransactionManager transactions;
    final List<Long> fixtureUsers = new ArrayList<>();
    final Map<Long, String> tokens = new HashMap<>();
    long manager, trainer, otherTrainer, barista, peer, skill, criterion;
    LocalDate today;

    long user(Role role, String name) {
        var row =
                users.saveAndFlush(
                        User.passwordUser(
                                "enh." + UUID.randomUUID(), null, name, "test-only", Set.of(role)));
        fixtureUsers.add(row.getId());
        tokens.put(
                row.getId(),
                completion.complete(row.getId(), row.getAuthorizationVersion()).accessToken());
        return row.getId();
    }

    void as(long id) {
        SecurityContextHolder.getContext()
                .setAuthentication(converter.convert(decoder.decode(tokens.get(id))));
    }

    void clean() {
        for (String table :
                List.of(
                        "criterion_scores",
                        "assessments",
                        "practice_evidence",
                        "training_materials",
                        "training_assignment_notices",
                        "training_program_enrollments",
                        "training_program_skills",
                        "training_programs")) jdbc.update("DELETE FROM " + table);
    }

    @BeforeEach
    void setup() {
        clean();
        today = LocalDate.now(ZoneOffset.UTC);
        manager = user(Role.MANAGER, "Enhancement Manager");
        trainer = user(Role.TRAINER, "Responsible Trainer");
        otherTrainer = user(Role.TRAINER, "Other Trainer");
        barista = user(Role.BARISTA, "Own Barista");
        peer = user(Role.BARISTA, "Peer Barista");
        as(trainer);
        var group =
                competencies.createGroup(
                        new GroupInput("Enhancement " + UUID.randomUUID(), "", null));
        var created =
                competencies.createSkill(
                        group.id(),
                        new SkillInput(
                                "Extraction",
                                "ONE_TO_FIVE",
                                List.of(new CriterionInput(null, "Accuracy", "")),
                                null));
        skill = created.id();
        criterion = created.criteria().get(0).id();
    }

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
        clean();
        users.deleteAllById(fixtureUsers);
    }

    ProgramView draft(List<Long> baristas) {
        as(manager);
        return training.create(
                new ProgramInput(
                        "Theory and face-to-face training",
                        "Reference knowledge",
                        today.plusDays(7),
                        trainer,
                        List.of(skill),
                        baristas,
                        null,
                        today.minusDays(1),
                        true));
    }

    ProgramView publish(ProgramView program) {
        as(manager);
        return training.transition(
                program.id(), new ProgramCommands.Lifecycle(program.version(), "PUBLISH"));
    }

    long noticeCount(long program) {
        return jdbc.queryForObject(
                "SELECT count(*) FROM training_assignment_notices n JOIN training_program_enrollments e ON e.id=n.enrollment_id WHERE e.program_id=?",
                Long.class,
                program);
    }

    void fails(Runnable action, int status) {
        assertThatThrownBy(action::run)
                .isInstanceOfSatisfying(
                        TrainingFailure.class,
                        error -> assertThat(error.status()).isEqualTo(status));
    }

    byte[] pdf() throws Exception {
        try (var doc = new PDDocument();
                var out = new ByteArrayOutputStream()) {
            doc.addPage(new PDPage());
            doc.save(out);
            return out.toByteArray();
        }
    }

    MediaUpload jpgUpload() {
        byte[] bytes = new byte[] {(byte) 0xff, (byte) 0xd8, (byte) 0xff, (byte) 0xe0, 0, 0, 0, 0};
        return new MediaUpload("image/jpeg", bytes.length, new java.io.ByteArrayInputStream(bytes));
    }

    JsonNode upload(long actor, Long program, String suppliedProgram, boolean forged, int expected)
            throws Exception {
        SecurityContextHolder.clearContext();
        byte[] bytes = new byte[] {(byte) 0xff, (byte) 0xd8, (byte) 0xff, (byte) 0xe0};
        var builder =
                multipart("/api/practice/evidence")
                        .file(
                                new org.springframework.mock.web.MockMultipartFile(
                                        "file", "evidence.jpg", "image/jpeg", bytes))
                        .param("skillId", String.valueOf(skill))
                        .contextPath("/api")
                        .servletPath("/practice/evidence")
                        .header("Authorization", "Bearer " + tokens.get(actor));
        if (suppliedProgram != null) builder.param("programId", suppliedProgram);
        else if (program != null) builder.param("programId", String.valueOf(program));
        if (forged) builder.param("enrollmentId", "999");
        var result = mvc.perform(builder).andReturn();
        assertThat(result.getResponse().getStatus())
                .as(result.getResponse().getContentAsString())
                .isEqualTo(expected);
        return json.readTree(result.getResponse().getContentAsString()).path("data");
    }

    JsonNode request(long actor, String method, String path, Object body, int expected)
            throws Exception {
        SecurityContextHolder.clearContext();
        var builder =
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request(
                                org.springframework.http.HttpMethod.valueOf(method), "/api" + path)
                        .contextPath("/api")
                        .servletPath(path.split("\\?", 2)[0])
                        .header("Authorization", "Bearer " + tokens.get(actor));
        if (body != null)
            builder.contentType("application/json").content(json.writeValueAsBytes(body));
        var result = mvc.perform(builder).andReturn();
        assertThat(result.getResponse().getStatus())
                .as(result.getResponse().getContentAsString())
                .isEqualTo(expected);
        return json.readTree(result.getResponse().getContentAsString()).path("data");
    }

    @Test
    void draftIsPrivateHasNoNoticesAndPublicationRevalidatesAllAssignments() throws Exception {
        as(manager);
        var empty =
                training.create(
                        new ProgramInput(
                                "Private draft",
                                "",
                                null,
                                trainer,
                                List.of(),
                                List.of(),
                                null,
                                null,
                                true));
        assertThat(empty.status()).isEqualTo("DRAFT");
        assertThat(empty.targetDate()).isNull();
        assertThat(noticeCount(empty.id())).isZero();
        as(barista);
        fails(() -> participation.readMyProgram(empty.id()), 404);
        as(manager);
        fails(
                () ->
                        training.transition(
                                empty.id(),
                                new ProgramCommands.Lifecycle(empty.version(), "PUBLISH")),
                400);
        var edited =
                training.update(
                        empty.id(),
                        new ProgramInput(
                                "Ready draft",
                                "",
                                today.plusDays(7),
                                trainer,
                                List.of(skill),
                                List.of(barista),
                                empty.version(),
                                today,
                                true));
        long enrollment = edited.baristas().get(0).enrollmentId(),
                link = edited.skills().get(0).linkId();
        var active = publish(edited);
        assertThat(active.status()).isEqualTo("ACTIVE");
        assertThat(active.baristas().get(0).enrollmentId()).isEqualTo(enrollment);
        assertThat(active.skills().get(0).linkId()).isEqualTo(link);
        assertThat(noticeCount(active.id())).isEqualTo(1);
        fails(
                () ->
                        training.transition(
                                active.id(),
                                new ProgramCommands.Lifecycle(active.version(), "PUBLISH")),
                409);
        assertThat(
                        jdbc.queryForObject(
                                "SELECT event_type FROM training_assignment_notices WHERE enrollment_id=?",
                                String.class,
                                enrollment))
                .isEqualTo("PUBLISHED");
        request(otherTrainer, "GET", "/training-programs/" + active.id(), null, 404);
    }

    @ParameterizedTest
    @ValueSource(strings = {"COMPLETED", "CANCELLED", "ARCHIVED"})
    void validOldEvidenceRemainsAssessableAfterClosureButNewSubmissionsAreDenied(String terminal) {
        var active = publish(draft(List.of(barista, peer)));
        as(barista);
        var first = practice.submitEvidence(active.id(), skill, "", jpgUpload());
        as(manager);
        var current = training.get(active.id());
        var closed =
                training.transition(
                        active.id(),
                        new ProgramCommands.Lifecycle(
                                current.version(),
                                terminal.equals("CANCELLED") ? "CANCEL" : "COMPLETE"));
        if (terminal.equals("ARCHIVED"))
            closed =
                    training.transition(
                            active.id(),
                            new ProgramCommands.Lifecycle(closed.version(), "ARCHIVE"));
        assertThat(closed.status()).isEqualTo(terminal);
        if (!terminal.equals("CANCELLED"))
            assertThat(closed.actualCompletionDate()).isEqualTo(today);
        as(barista);
        fails(() -> practice.submitEvidence(active.id(), skill, "", jpgUpload()), 409);
        as(otherTrainer);
        fails(() -> participation.requireProgressScope(active.id()), 404);
        as(trainer);
        assessments.submitAssessment(
                new AssessmentInput(
                        first.id(),
                        0.0,
                        "Competency threshold is independent",
                        List.of(new CriterionScoreInput(criterion, 1.0))));
        var report = progress.get(active.id());
        assertThat(report.completedBaristas()).isEqualTo(1);
        assertThat(report.overallPercentage()).isEqualTo(50.0);
        assertThat(report.baristas().get(0).assessedSkills()).isEqualTo(1);
        assertThat(report.baristas().get(0).pendingSkills()).isZero();
        as(barista);
        var own = progress.get(active.id());
        assertThat(own.baristas()).hasSize(1);
        assertThat(own.overallPercentage()).isEqualTo(100.0);
        assertThat(progress.listMine("", 0, 50).items().get(0).progressPercentage())
                .isEqualTo(100.0);
        assertThat(
                        jdbc.queryForObject(
                                "SELECT count(*) FROM certificates WHERE barista_id=?",
                                Integer.class,
                                barista))
                .isZero();
        assertThat(
                        jdbc.queryForObject(
                                "SELECT status FROM training_programs WHERE id=?",
                                String.class,
                                active.id()))
                .isEqualTo(terminal);
    }

    @Test
    void legacyEvidenceIsNeverAttributedAndKeepsItsAssessmentWorkflow() {
        var active = publish(draft(List.of(barista)));
        as(barista);
        Long oldId =
                jdbc.queryForObject(
                        "INSERT INTO practice_evidence(barista_id,skill_id,file_url) VALUES (?,?,'https://example.org/legacy') RETURNING id",
                        Long.class,
                        barista,
                        skill);
        assertThatThrownBy(() -> practice.submitEvidence(0L, skill, "", jpgUpload()))
                .isInstanceOfSatisfying(
                        TrainingFailure.class, error -> assertThat(error.status()).isEqualTo(400));
        as(trainer);
        assessments.submitAssessment(
                new AssessmentInput(
                        oldId,
                        75.0,
                        "Legacy preserved",
                        List.of(new CriterionScoreInput(criterion, 3.0))));
        assertThat(progress.get(active.id()).overallPercentage()).isEqualTo(0.0);
        assertThat(
                        jdbc.queryForObject(
                                "SELECT program_id FROM practice_evidence WHERE id=?",
                                Long.class,
                                oldId))
                .isNull();
    }

    @Test
    void materialsAreScopedValidatedAndSafeAcrossDocumentDuplication() throws Exception {
        var source = draft(List.of(barista));
        as(manager);
        fails(
                () ->
                        materials.save(
                                source.id(),
                                null,
                                new MaterialInput(
                                        source.version(),
                                        "Unsafe",
                                        "REFERENCE_LINK",
                                        "",
                                        "javascript:alert(1)",
                                        null)),
                400);
        var note =
                materials.save(
                        source.id(),
                        null,
                        new MaterialInput(
                                source.version(),
                                "Extraction theory",
                                "THEORY_NOTE",
                                "<script>text only</script>",
                                null,
                                source.skills().get(0).linkId()));
        var current = training.get(source.id());
        var document =
                materials.save(
                        source.id(),
                        null,
                        new MaterialInput(
                                current.version(), "Theory PDF", "PDF_DOCUMENT", "", null, null));
        current = training.get(source.id());
        final long version = current.version();
        final long documentId = document.id();
        fails(
                () ->
                        materials.upload(
                                source.id(),
                                documentId,
                                version,
                                "fake.pdf",
                                "%PDF-fake".getBytes()),
                400);
        document = materials.upload(source.id(), document.id(), version, "theory.pdf", pdf());
        var copied =
                materials.duplicate(
                        source.id(),
                        new ProgramCommands.Duplicate(
                                training.get(source.id()).version(), "New batch"));
        assertThat(copied.status()).isEqualTo("DRAFT");
        assertThat(copied.id()).isNotEqualTo(source.id());
        assertThat(copied.baristas()).isEmpty();
        assertThat(copied.startDate()).isNull();
        assertThat(copied.targetDate()).isNull();
        assertThat(noticeCount(copied.id())).isZero();
        var copyDoc =
                materials.list(copied.id()).stream()
                        .filter(m -> m.category().equals("PDF_DOCUMENT"))
                        .findFirst()
                        .orElseThrow();
        materials.remove(source.id(), document.id(), training.get(source.id()).version());
        assertThat(materials.download(copied.id(), copyDoc.id()).bytes())
                .startsWith("%PDF-".getBytes());
        as(barista);
        fails(() -> materials.list(copied.id()), 404);
        as(manager);
        var active = publish(training.get(source.id()));
        as(barista);
        assertThat(materials.list(active.id()).get(0).content())
                .isEqualTo("<script>text only</script>");
        request(peer, "GET", "/training-programs/" + active.id() + "/materials", null, 404);
        as(manager);
        fails(() -> materials.remove(source.id(), note.id(), source.version()), 409);
    }

    @Test
    void dateExtensionNoticeSnapshotAndConcurrencyAreAtomic() {
        var active = publish(draft(List.of(barista)));
        as(manager);
        fails(
                () ->
                        training.extendDeadline(
                                active.id(),
                                new ProgramCommands.Deadline(
                                        active.version(), active.targetDate())),
                400);
        var updated =
                training.extendDeadline(
                        active.id(),
                        new ProgramCommands.Deadline(
                                active.version(), active.targetDate().plusDays(3)));
        assertThat(updated.version()).isGreaterThan(active.version());
        assertThat(noticeCount(active.id())).isEqualTo(2);
        fails(
                () ->
                        training.extendDeadline(
                                active.id(),
                                new ProgramCommands.Deadline(
                                        active.version(), active.targetDate().plusDays(4))),
                409);
        assertThat(noticeCount(active.id())).isEqualTo(2);
        assertThat(
                        jdbc.queryForList(
                                "SELECT target_date_snapshot FROM training_assignment_notices ORDER BY id",
                                LocalDate.class))
                .containsExactly(active.targetDate(), updated.targetDate());
        fails(
                () ->
                        training.update(
                                updated.id(),
                                new ProgramInput(
                                        updated.name(),
                                        "",
                                        today.minusDays(3),
                                        trainer,
                                        List.of(skill),
                                        List.of(barista),
                                        updated.version(),
                                        today,
                                        false)),
                400);
    }

    @Test
    void allResultFiltersSortAndSelectorCountsRespectTrainerScope() throws Exception {
        var a = publish(draft(List.of(barista)));
        as(manager);
        var b =
                training.create(
                        new ProgramInput(
                                "Z batch",
                                "",
                                today.plusDays(1),
                                otherTrainer,
                                List.of(skill),
                                List.of(barista),
                                null));
        var draft = draft(List.of(peer));
        var page =
                training.list(
                        "", 0, 1, new ProgramFilter("ACTIVE", null, skill, null, "NAME", "DESC"));
        assertThat(page.totalElements()).isEqualTo(2);
        assertThat(page.items().get(0).id()).isEqualTo(b.id());
        assertThat(page.statistics().total()).isEqualTo(3);
        as(trainer);
        assertThat(
                        training.list(
                                        "",
                                        0,
                                        10,
                                        new ProgramFilter(
                                                null, null, skill, null, "DEADLINE", "ASC"))
                                .totalElements())
                .isEqualTo(2);
        fails(
                () ->
                        training.list(
                                "",
                                0,
                                10,
                                new ProgramFilter(null, otherTrainer, null, null, "ID", "ASC")),
                403);
        assertThat(
                        training.assignmentOptions(Role.BARISTA, "Own Barista", 0, 10)
                                .items()
                                .get(0)
                                .activeProgramCount())
                .isEqualTo(1);
        as(manager);
        assertThat(
                        training.assignmentOptions(Role.BARISTA, "Own Barista", 0, 10)
                                .items()
                                .get(0)
                                .activeProgramCount())
                .isEqualTo(2);
        request(trainer, "GET", "/training-programs?sort=name;drop", null, 400);
        request(trainer, "GET", "/training-programs?userId=" + peer, null, 400);
    }

    @Test
    void unavailableRequiredCompetenciesNeverProduceAFalseCompletion() {
        var active = publish(draft(List.of(barista)));
        jdbc.update("UPDATE competency_skills SET status='ARCHIVED' WHERE id=?", skill);
        as(barista);
        var result = progress.get(active.id());
        assertThat(result.available()).isFalse();
        assertThat(result.overallPercentage()).isNull();
        assertThat(result.baristas().get(0).skills().get(0).status()).isEqualTo("UNAVAILABLE");
    }

    @Test
    void lockedProgramRejectsLifecycleAndDeadlineWithoutWritingNotices() throws Exception {
        var active = publish(draft(List.of(barista)));
        var locked = new java.util.concurrent.CountDownLatch(1);
        var release = new java.util.concurrent.CountDownLatch(1);
        var executor = java.util.concurrent.Executors.newSingleThreadExecutor();
        var held =
                executor.submit(
                        () ->
                                new org.springframework.transaction.support.TransactionTemplate(
                                                transactions)
                                        .execute(
                                                status -> {
                                                    jdbc.queryForObject(
                                                            "SELECT id FROM training_programs WHERE id=? FOR UPDATE",
                                                            Long.class,
                                                            active.id());
                                                    locked.countDown();
                                                    try {
                                                        release.await(
                                                                10,
                                                                java.util.concurrent.TimeUnit
                                                                        .SECONDS);
                                                    } catch (InterruptedException error) {
                                                        Thread.currentThread().interrupt();
                                                        throw new IllegalStateException(error);
                                                    }
                                                    return null;
                                                }));
        try {
            assertThat(locked.await(5, java.util.concurrent.TimeUnit.SECONDS)).isTrue();
            as(manager);
            fails(
                    () ->
                            training.transition(
                                    active.id(),
                                    new ProgramCommands.Lifecycle(active.version(), "COMPLETE")),
                    409);
            fails(
                    () ->
                            training.extendDeadline(
                                    active.id(),
                                    new ProgramCommands.Deadline(
                                            active.version(), active.targetDate().plusDays(3))),
                    409);
            as(barista);
            fails(() -> practice.submitEvidence(active.id(), skill, "", jpgUpload()), 409);
            assertThat(jdbc.queryForObject("SELECT count(*) FROM practice_evidence", Integer.class))
                    .isZero();
            assertThat(noticeCount(active.id())).isEqualTo(1);
        } finally {
            release.countDown();
            held.get(5, java.util.concurrent.TimeUnit.SECONDS);
            executor.shutdownNow();
        }
    }

    @Test
    void noticePersistenceFailureRollsBackDeadlineAndVersion() {
        var active = publish(draft(List.of(barista)));
        as(manager);
        jdbc.execute(
                "CREATE FUNCTION uc03_fail_deadline_notice() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN IF NEW.event_type='DEADLINE_UPDATED' THEN RAISE EXCEPTION 'test notice rollback'; END IF; RETURN NEW; END $$");
        jdbc.execute(
                "CREATE TRIGGER uc03_fail_deadline_notice BEFORE INSERT ON training_assignment_notices FOR EACH ROW EXECUTE FUNCTION uc03_fail_deadline_notice()");
        try {
            assertThatThrownBy(
                            () ->
                                    training.extendDeadline(
                                            active.id(),
                                            new ProgramCommands.Deadline(
                                                    active.version(),
                                                    active.targetDate().plusDays(2))))
                    .isInstanceOf(RuntimeException.class);
            var retained = training.get(active.id());
            assertThat(retained.version()).isEqualTo(active.version());
            assertThat(retained.targetDate()).isEqualTo(active.targetDate());
            assertThat(noticeCount(active.id())).isEqualTo(1);
        } finally {
            jdbc.execute("DROP TRIGGER uc03_fail_deadline_notice ON training_assignment_notices");
            jdbc.execute("DROP FUNCTION uc03_fail_deadline_notice()");
        }
    }

    @Test
    void uploadedDocumentAndAggregateBothRollBackWithTheOuterTransaction() throws Exception {
        var draft = draft(List.of(barista));
        as(manager);
        var material =
                materials.save(
                        draft.id(),
                        null,
                        new MaterialInput(
                                draft.version(),
                                "Transaction PDF",
                                "PDF_DOCUMENT",
                                "",
                                null,
                                null));
        byte[] bytes = pdf();
        long version = training.get(draft.id()).version();
        var directory = java.nio.file.Path.of("target/test-training-documents");
        java.nio.file.Files.createDirectories(directory);
        java.util.Set<java.nio.file.Path> before;
        try (var entries = java.nio.file.Files.list(directory)) {
            before = entries.collect(java.util.stream.Collectors.toSet());
        }
        assertThatThrownBy(
                        () ->
                                new org.springframework.transaction.support.TransactionTemplate(
                                                transactions)
                                        .execute(
                                                status -> {
                                                    materials.upload(
                                                            draft.id(),
                                                            material.id(),
                                                            version,
                                                            "theory.pdf",
                                                            bytes);
                                                    throw new IllegalStateException(
                                                            "test outer rollback");
                                                }))
                .isInstanceOf(IllegalStateException.class);
        assertThat(training.get(draft.id()).version()).isEqualTo(version);
        assertThat(materials.list(draft.id()).get(0).documentAvailable()).isFalse();
        try (var entries = java.nio.file.Files.list(directory)) {
            assertThat(entries.collect(java.util.stream.Collectors.toSet())).isEqualTo(before);
        }
    }

    @Test
    void everyNewSubmissionRequiresAnActiveAuthorizedProgramAndStrictServerDerivedReferences()
            throws Exception {
        var active = publish(draft(List.of(barista)));
        upload(barista, null, null, false, 400);
        for (String invalid : new String[] {"invalid", "1.5", "0", "-1"})
            upload(barista, null, invalid, false, 400);
        upload(barista, active.id(), null, true, 400);
        upload(peer, active.id(), null, false, 404);
        var saved = upload(barista, active.id(), null, false, 201);
        as(manager);
        var latest = training.get(active.id());
        training.transition(
                active.id(), new ProgramCommands.Lifecycle(latest.version(), "COMPLETE"));
        upload(barista, active.id(), null, false, 409);
        request(
                otherTrainer,
                "POST",
                "/assessments/submit",
                new AssessmentInput(
                        saved.path("id").asLong(),
                        50.0,
                        "Denied",
                        List.of(new CriterionScoreInput(criterion, 2.0))),
                404);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM assessments", Integer.class)).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"COMPLETED", "CANCELLED", "ARCHIVED"})
    void unsubmittedMediaDraftNeverCountsAndCannotSubmitAfterProgramClosure(String terminal) {
        var active = publish(draft(List.of(barista)));
        as(barista);
        var saved = practice.saveDraft(active.id(), skill, "Draft coaching", jpgUpload());
        assertThat(saved.participation().programId()).isEqualTo(active.id());
        assertThat(progress.get(active.id()).overallPercentage()).isEqualTo(0.0);
        assertThat(progress.get(active.id()).baristas().get(0).pendingSkills()).isZero();
        assertThat(practice.listHistory()).isEmpty();
        as(manager);
        assertThat(training.get(active.id()).canReassignTrainer()).isTrue();
        var current = training.get(active.id());
        var closed =
                training.transition(
                        active.id(),
                        new ProgramCommands.Lifecycle(
                                current.version(),
                                terminal.equals("CANCELLED") ? "CANCEL" : "COMPLETE"));
        if (terminal.equals("ARCHIVED"))
            training.transition(
                    active.id(), new ProgramCommands.Lifecycle(closed.version(), "ARCHIVE"));
        as(barista);
        fails(() -> practice.submitDraft(saved.id(), active.id()), 409);
        assertThat(practice.updateDraft(saved.id(), "Preserved personal draft", null).status())
                .isEqualTo("DRAFT");
        assertThat(practice.listDrafts().get(0).participation()).isEqualTo(saved.participation());
        assertThat(progress.get(active.id()).overallPercentage()).isEqualTo(0.0);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM assessments", Integer.class)).isZero();
    }

    @Test
    void retiredAndReactivatedAssignmentDoesNotSilentlyRebindAnUnsubmittedDraft() {
        var active = publish(draft(List.of(barista, peer)));
        as(barista);
        var saved = practice.saveDraft(active.id(), skill, "Old activation", jpgUpload());
        as(manager);
        var current = training.get(active.id());
        var retired =
                training.update(
                        active.id(),
                        new ProgramInput(
                                current.name(),
                                current.description(),
                                current.targetDate(),
                                trainer,
                                List.of(skill),
                                List.of(peer),
                                current.version(),
                                current.startDate(),
                                false));
        training.update(
                active.id(),
                new ProgramInput(
                        retired.name(),
                        retired.description(),
                        retired.targetDate(),
                        trainer,
                        List.of(skill),
                        List.of(barista, peer),
                        retired.version(),
                        retired.startDate(),
                        false));
        as(barista);
        assertThatThrownBy(() -> practice.submitDraft(saved.id(), active.id()))
                .isInstanceOfSatisfying(
                        edu.hcmute.brewskill.practice.service.PracticeFailure.class,
                        error -> assertThat(error.getStatus()).isEqualTo(409));
        assertThat(practice.listDrafts().get(0).participation()).isEqualTo(saved.participation());
        assertThat(progress.get(active.id()).baristas().get(0).pendingSkills()).isZero();
    }

    @Test
    void legacyMediaDraftBindsOnlyOnExplicitEligibleSubmissionAndThenUpdatesRealProgress() {
        var active = publish(draft(List.of(barista)));
        as(barista);
        var saved = practice.saveDraft(active.id(), skill, "Legacy media Draft", jpgUpload());
        jdbc.update(
                "UPDATE practice_evidence SET program_id=NULL,program_skill_id=NULL,enrollment_id=NULL,enrollment_activation_version=NULL WHERE id=?",
                saved.id());
        fails(() -> practice.submitDraft(saved.id(), 0), 400);
        assertThat(practice.listDrafts().get(0).participation()).isNull();
        var submitted = practice.submitDraft(saved.id(), active.id());
        assertThat(submitted.id()).isEqualTo(saved.id());
        assertThat(submitted.status()).isEqualTo("PENDING");
        assertThat(submitted.participation().programId()).isEqualTo(active.id());
        assertThat(
                        jdbc.queryForObject(
                                "SELECT program_id FROM practice_evidence WHERE id=?",
                                Long.class,
                                saved.id()))
                .isEqualTo(active.id());
        assertThat(progress.get(active.id()).baristas().get(0).pendingSkills()).isEqualTo(1);
        as(trainer);
        assessments.submitAssessment(
                new AssessmentInput(
                        saved.id(),
                        90.0,
                        "Reviewed",
                        List.of(new CriterionScoreInput(criterion, 3.0))));
        assertThat(progress.get(active.id()).overallPercentage()).isEqualTo(100.0);
        assertThat(training.get(active.id()).status()).isEqualTo("ACTIVE");
        assertThat(
                        jdbc.queryForObject(
                                "SELECT count(*) FROM certificates WHERE barista_id=?",
                                Integer.class,
                                barista))
                .isZero();
    }

    @Test
    void unrelatedTrainerCannotReadScopedMediaAndInvalidNotesCannotLeaveOrphanFiles()
            throws Exception {
        var active = publish(draft(List.of(barista)));
        as(barista);
        var saved = practice.saveDraft(active.id(), skill, "Owned media", jpgUpload());
        request(otherTrainer, "GET", "/practice/evidence/" + saved.id() + "/media", null, 404);
        as(barista);
        var directory = java.nio.file.Path.of("target/test-practice-media");
        java.util.Set<java.nio.file.Path> before;
        try (var entries = java.nio.file.Files.list(directory)) {
            before = entries.collect(java.util.stream.Collectors.toSet());
        }
        assertThatThrownBy(
                        () ->
                                practice.submitEvidence(
                                        active.id(), skill, "x".repeat(2001), jpgUpload()))
                .isInstanceOfSatisfying(
                        edu.hcmute.brewskill.practice.service.PracticeFailure.class,
                        error -> assertThat(error.getStatus()).isEqualTo(400));
        assertThatThrownBy(() -> practice.updateDraft(saved.id(), "x".repeat(2001), jpgUpload()))
                .isInstanceOfSatisfying(
                        edu.hcmute.brewskill.practice.service.PracticeFailure.class,
                        error -> assertThat(error.getStatus()).isEqualTo(400));
        try (var entries = java.nio.file.Files.list(directory)) {
            assertThat(entries.collect(java.util.stream.Collectors.toSet())).isEqualTo(before);
        }
        assertThat(practice.listDrafts().get(0).notes()).isEqualTo("Owned media");
    }
}
