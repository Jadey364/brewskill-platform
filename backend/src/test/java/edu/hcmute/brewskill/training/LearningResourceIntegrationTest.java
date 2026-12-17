package edu.hcmute.brewskill.training;

import static edu.hcmute.brewskill.training.dto.LearningResources.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.hcmute.brewskill.competency.dto.*;
import edu.hcmute.brewskill.competency.service.CompetencyService;
import edu.hcmute.brewskill.identity.IdentityTestInitializer;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.security.IdentityJwtAuthenticationConverter;
import edu.hcmute.brewskill.identity.service.AuthenticationCompletion;
import edu.hcmute.brewskill.training.dao.LearningResourceStore;
import edu.hcmute.brewskill.training.dto.ProgramInput;
import edu.hcmute.brewskill.training.service.*;
import edu.hcmute.brewskill.training.storage.LearningMediaStorage;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.*;
import javax.imageio.ImageIO;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class LearningResourceIntegrationTest {
    private static final String QUOTE = "Weigh the coffee dose before brewing.";
    @Autowired LearningResourceService learning;
    @Autowired LearningResourceStore store;
    @Autowired CompetencyService competency;
    @Autowired TrainingProgramService training;
    @Autowired UserRepository users;
    @Autowired AuthenticationCompletion completion;
    @Autowired JwtDecoder decoder;
    @Autowired IdentityJwtAuthenticationConverter converter;
    @Autowired TransactionTemplate transactions;
    @Autowired JdbcTemplate jdbc;
    @Autowired MockMvc mvc;
    @Autowired PracticalMediaService practical;
    @Autowired LearningMediaStorage media;

    private final Map<Long, String> tokens = new HashMap<>();
    private final List<Long> resources = new ArrayList<>();
    private final List<Long> programs = new ArrayList<>();
    private final List<UUID> practicalAssets = new ArrayList<>();

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
        for (long id : resources) {
            for (String table :
                    List.of(
                            "learning_quiz_attempts",
                            "learning_progress",
                            "learning_usage_reviews")) {
                jdbc.update(
                        "DELETE FROM "
                                + table
                                + " WHERE usage_id IN (SELECT id FROM learning_program_usages WHERE resource_id=?)",
                        id);
            }
            for (String table :
                    List.of(
                            "learning_program_usages",
                            "learning_generation_jobs",
                            "learning_resource_reviews",
                            "learning_resource_skills",
                            "learning_resource_versions")) {
                jdbc.update("DELETE FROM " + table + " WHERE resource_id=?", id);
            }
            jdbc.update("DELETE FROM learning_resources WHERE id=?", id);
        }
        for (long id : programs) {
            jdbc.update(
                    "DELETE FROM training_assignment_notices WHERE enrollment_id IN (SELECT id FROM training_program_enrollments WHERE program_id=?)",
                    id);
            jdbc.update("DELETE FROM training_program_enrollments WHERE program_id=?", id);
            jdbc.update("DELETE FROM training_program_skills WHERE program_id=?", id);
            jdbc.update("DELETE FROM training_programs WHERE id=?", id);
        }
        for (UUID id : practicalAssets) {
            jdbc.update("DELETE FROM learning_practical_media WHERE id=?", id);
            media.discardPractical(id);
        }
        users.deleteAllById(tokens.keySet());
    }

    @Test
    void practicalAssetApprovalAndMissingFootageCannotBypassReview() throws Exception {
        long trainer = user(Role.TRAINER), other = user(Role.TRAINER);
        long manager = user(Role.MANAGER), learner = user(Role.BARISTA);
        as(trainer);
        var group =
                competency.createGroup(new GroupInput("Practical " + UUID.randomUUID(), "", null));
        long skill =
                competency
                        .createSkill(
                                group.id(),
                                new SkillInput(
                                        "Dosing",
                                        "ONE_TO_FIVE",
                                        List.of(new CriterionInput(null, "Measure", "")),
                                        null))
                        .id();
        var details =
                new PracticalMediaInput(
                        skill,
                        "Scale reference",
                        "Test image of a scale",
                        "REFERENCE",
                        "dosing, scale",
                        "Test author",
                        "Owned test fixture",
                        "Test credit",
                        null);
        assertThatThrownBy(
                        () ->
                                practical.upload(
                                        details,
                                        "image/png",
                                        3,
                                        new ByteArrayInputStream(new byte[3])))
                .isInstanceOf(TrainingFailure.class);
        var png = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB), "png", png);
        var uploaded =
                practical.upload(
                        details,
                        "image/png",
                        png.size(),
                        new ByteArrayInputStream(png.toByteArray()));
        practicalAssets.add(uploaded.id());
        assertThat(uploaded.status()).isEqualTo("DRAFT");
        assertThat(practical.read(uploaded.id()).resource().getContentAsByteArray())
                .isEqualTo(png.toByteArray());
        as(other);
        assertThat(practical.list(skill, "scale")).isEmpty();
        assertThatThrownBy(() -> practical.read(uploaded.id())).isInstanceOf(TrainingFailure.class);
        assertThatThrownBy(() -> practical.review(uploaded.id(), command(1, "APPROVE")))
                .isInstanceOf(TrainingFailure.class);
        as(manager);
        assertThat(practical.review(uploaded.id(), command(1, "APPROVE")).status())
                .isEqualTo("APPROVED");
        assertThatThrownBy(() -> practical.review(uploaded.id(), command(1, "APPROVE")))
                .isInstanceOf(TrainingFailure.class);
        as(other);
        assertThat(practical.list(skill, "scale"))
                .extracting(PracticalMedia::id)
                .containsExactly(uploaded.id());
        mvc.perform(
                        get("/api/learning/practical-media/{id}/file", uploaded.id())
                                .contextPath("/api")
                                .header("Authorization", "Bearer " + tokens.get(learner)))
                .andExpect(status().isForbidden());

        as(trainer);
        var metadata =
                new Metadata(
                        "Dosing tutorial",
                        "Source-based practical training",
                        "Extraction",
                        List.of(skill));
        var created =
                learning.create(
                        new Edit(null, null, metadata, null),
                        new LearningResourceService.Upload("source.pdf", pdf()));
        long id = created.resource().id();
        resources.add(id);
        var citation = List.of(new Citation(1, QUOTE));
        var wrong =
                new Scene(
                        "Dosing",
                        "Weigh the grounds",
                        QUOTE,
                        "Check the scale",
                        "",
                        "",
                        "",
                        "Close-up of the scale",
                        uploaded.id(),
                        null,
                        null,
                        citation);
        var scene =
                new Scene(
                        wrong.title(),
                        wrong.action(),
                        wrong.narration(),
                        wrong.quality(),
                        "",
                        "",
                        "",
                        wrong.mediaRequirement(),
                        null,
                        null,
                        uploaded.id(),
                        citation);
        var bank = bank();
        var unsuitable =
                new Tutorial(
                        List.of("Measure dose"),
                        List.of("Scale"),
                        List.of("Weigh twice"),
                        List.of(wrong, wrong));
        assertThatThrownBy(
                        () ->
                                learning.edit(
                                        id,
                                        new Edit(
                                                1,
                                                null,
                                                metadata,
                                                new Content(
                                                        bank.lessons(),
                                                        bank.slides(),
                                                        bank.questions(),
                                                        bank.quizRules(),
                                                        unsuitable)),
                                        null))
                .isInstanceOf(TrainingFailure.class);
        var missing =
                new Tutorial(
                        unsuitable.objectives(),
                        unsuitable.equipment(),
                        unsuitable.practice(),
                        List.of(scene, scene));
        var edited =
                learning.edit(
                        id,
                        new Edit(
                                1,
                                null,
                                metadata,
                                new Content(
                                        bank.lessons(),
                                        bank.slides(),
                                        bank.questions(),
                                        bank.quizRules(),
                                        missing)),
                        null);
        assertThat(edited.version().status()).isEqualTo(ContentStatus.DRAFT);
        assertThat(edited.version().videoAvailable()).isFalse();
        assertThat(edited.content().tutorial().scenes()).containsExactly(scene, scene);
        assertThatThrownBy(() -> learning.review(id, command(2, "SUBMIT")))
                .isInstanceOf(TrainingFailure.class)
                .hasMessageContaining("every practical scene");
    }

    @Test
    void approvalAndPublicationPinAReviewedVersionAndQuizHistory() throws Exception {
        long manager = user(Role.MANAGER), trainer = user(Role.TRAINER), other = user(Role.TRAINER);
        long learner = user(Role.BARISTA), peer = user(Role.BARISTA);
        as(trainer);
        var group =
                competency.createGroup(new GroupInput("Learning " + UUID.randomUUID(), "", null));
        long skill =
                competency
                        .createSkill(
                                group.id(),
                                new SkillInput(
                                        "Dose",
                                        "ONE_TO_FIVE",
                                        List.of(new CriterionInput(null, "Measure", "")),
                                        null))
                        .id();
        var metadata =
                new Metadata(
                        "Espresso dose",
                        "Technique grounded in a PDF",
                        "Extraction",
                        List.of(skill));
        byte[] pdf = pdf();
        var resource =
                learning.create(
                        new Edit(null, null, metadata, null),
                        new LearningResourceService.Upload("source.pdf", pdf));
        long id = resource.resource().id();
        resources.add(id);
        assertThat(learning.library("dose", "extraction", "DRAFT", skill, false, 0))
                .extracting(LibraryItem::id)
                .contains(id);
        as(other);
        assertThatThrownBy(() -> learning.resource(id, 1)).isInstanceOf(TrainingFailure.class);
        as(manager);
        long program = program(trainer, learner, skill);
        long reuseProgram = program(trainer, learner, skill);
        assertThatThrownBy(() -> learning.attach(program, new Attach(id, 1)))
                .isInstanceOf(TrainingFailure.class);

        // The worker's provider output is supplied here to isolate version and authorization
        // behavior.
        transactions.executeWithoutResult(
                status -> {
                    store.enqueue(id, 1, "GENERATE");
                    var first = store.claim(UUID.randomUUID(), true).orElseThrow();
                    assertThat(store.claim(UUID.randomUUID(), true)).isEmpty();
                    store.fail(first, "Provider unavailable");
                    assertThat(store.retry(id, 1, true)).isTrue();
                    var second = store.claim(UUID.randomUUID(), true).orElseThrow();
                    assertThat(store.complete(first, bank(), UUID.randomUUID())).isFalse();
                    assertThat(store.complete(second, bank(), UUID.randomUUID())).isTrue();
                });
        assertThat(learning.review(id, command(1, "SUBMIT")).version().status())
                .isEqualTo(ContentStatus.TRAINER_REVIEW);
        assertThatThrownBy(() -> learning.review(id, command(1, "APPROVE")))
                .isInstanceOf(TrainingFailure.class);
        as(trainer);
        assertThatThrownBy(() -> learning.review(id, command(1, "REQUEST_REVISION")))
                .isInstanceOf(TrainingFailure.class);
        assertThat(learning.review(id, command(1, "APPROVE")).version().status())
                .isEqualTo(ContentStatus.MANAGER_APPROVAL);
        assertThatThrownBy(() -> learning.review(id, command(1, "APPROVE")))
                .isInstanceOf(TrainingFailure.class);
        as(manager);
        assertThat(learning.review(id, command(1, "APPROVE")).resource().latestApprovedVersion())
                .isEqualTo(1);
        as(other);
        assertThat(learning.resource(id, null).version().version()).isEqualTo(1);
        assertThatThrownBy(() -> learning.attach(program, new Attach(id, 1)))
                .isInstanceOf(TrainingFailure.class);
        as(trainer);
        var usage = learning.attach(program, new Attach(id, 1));
        var reuse = learning.attach(reuseProgram, new Attach(id, 1));
        assertThatThrownBy(() -> learning.usageDecision(program, usage.id(), command(1, "APPROVE")))
                .isInstanceOf(TrainingFailure.class);
        as(manager);
        assertThatThrownBy(() -> learning.usageDecision(program, usage.id(), command(1, "PUBLISH")))
                .isInstanceOf(TrainingFailure.class);
        learning.usageDecision(program, usage.id(), command(1, "APPROVE"));
        learning.usageDecision(program, usage.id(), command(2, "PUBLISH"));
        assertThat(learning.usages(reuseProgram))
                .singleElement()
                .satisfies(
                        row -> {
                            assertThat(row.id()).isEqualTo(reuse.id());
                            assertThat(row.status()).isEqualTo("PENDING");
                        });
        var changed =
                learning.edit(
                        id,
                        new Edit(
                                1,
                                null,
                                new Metadata(
                                        "New draft",
                                        "Updated theory",
                                        "Extraction",
                                        List.of(skill)),
                                null),
                        null);
        assertThat(changed.version().version()).isEqualTo(2);
        assertThat(changed.resource().latestApprovedVersion()).isEqualTo(1);
        assertThatThrownBy(() -> learning.review(id, command(1, "APPROVE")))
                .isInstanceOf(TrainingFailure.class);
        assertThat(learning.usages(program))
                .singleElement()
                .satisfies(row -> assertThat(row.resourceVersion()).isEqualTo(1));

        as(learner);
        assertThat(learning.learnerUsages(reuseProgram)).isEmpty();
        assertThat(learning.learn(program, usage.id()).usage().name()).isEqualTo("Espresso dose");
        assertThat(learning.progress(program, usage.id(), new Activity(0, 5, false)).lessonsRead())
                .containsExactly(0);
        var first = learning.startAttempt(program, usage.id());
        var second = learning.startAttempt(program, usage.id());
        assertThat(new HashSet<>(first.questions().stream().map(PracticeQuestion::prompt).toList()))
                .isNotEqualTo(
                        new HashSet<>(
                                second.questions().stream()
                                        .map(PracticeQuestion::prompt)
                                        .toList()));
        var correct =
                second.questions().stream()
                        .map(question -> question.options().indexOf("A scale"))
                        .toList();
        assertThat(learning.submit(program, usage.id(), second.id(), new Answers(correct)).score())
                .isEqualTo(100);
        assertThat(learning.history(program, usage.id(), 0))
                .satisfies(
                        history -> {
                            assertThat(history.latestScore()).isEqualTo(100);
                            assertThat(history.bestScore()).isEqualTo(100);
                            assertThat(history.coverage())
                                    .extracting(TopicCoverage::correctQuestions)
                                    .containsExactly(2);
                        });
        as(peer);
        assertThatThrownBy(() -> learning.learn(program, usage.id()))
                .isInstanceOf(TrainingFailure.class);
        mvc.perform(
                        get(
                                        "/api/learning/learner/{program}/{usage}/media/source",
                                        program,
                                        usage.id())
                                .contextPath("/api")
                                .header("Authorization", "Bearer " + tokens.get(peer)))
                .andExpect(status().isNotFound());
        mvc.perform(
                        get("/api/learning/library")
                                .contextPath("/api")
                                .header("Authorization", "Bearer " + tokens.get(learner)))
                .andExpect(status().isForbidden());
        mvc.perform(
                        get(
                                        "/api/learning/learner/{program}/{usage}/media/source",
                                        program,
                                        usage.id())
                                .contextPath("/api")
                                .header("Authorization", "Bearer " + tokens.get(learner)))
                .andExpect(status().isOk());
    }

    private long user(Role role) {
        var user =
                users.saveAndFlush(
                        User.passwordUser(
                                "learning." + UUID.randomUUID(),
                                null,
                                "Test " + role,
                                "test-only",
                                Set.of(role)));
        tokens.put(
                user.getId(),
                completion.complete(user.getId(), user.getAuthorizationVersion()).accessToken());
        return user.getId();
    }

    private void as(long id) {
        SecurityContextHolder.getContext()
                .setAuthentication(converter.convert(decoder.decode(tokens.get(id))));
    }

    private long program(long trainer, long learner, long skill) {
        long program =
                training.create(
                                new ProgramInput(
                                        "Learning program " + UUID.randomUUID(),
                                        "Theory",
                                        LocalDate.now().plusDays(4),
                                        trainer,
                                        List.of(skill),
                                        List.of(learner),
                                        null))
                        .id();
        programs.add(program);
        return program;
    }

    private static Command command(int version, String action) {
        return new Command(version, action, "");
    }

    private static Content bank() {
        var sources = List.of(new Citation(1, QUOTE));
        var slide = new Slide("Coffee dose", List.of(QUOTE), QUOTE, sources);
        return new Content(
                List.of(new Lesson("Measure the dose", QUOTE, sources)),
                List.of(slide, slide),
                List.of(
                                "Which tool measures dose?",
                                "How can you weigh each dose?",
                                "Which tool checks dose consistently?")
                        .stream()
                        .map(
                                prompt ->
                                        new Question(
                                                prompt,
                                                "Dose",
                                                Difficulty.EASY,
                                                List.of("A scale", "A spoon"),
                                                0,
                                                QUOTE,
                                                sources))
                        .toList(),
                new QuizRules(2, Map.of(), Map.of()));
    }

    private static byte[] pdf() throws Exception {
        try (var pdf = new PDDocument();
                var bytes = new ByteArrayOutputStream()) {
            var page = new PDPage();
            pdf.addPage(page);
            try (var writer = new PDPageContentStream(pdf, page)) {
                writer.beginText();
                writer.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 14);
                writer.newLineAtOffset(50, 700);
                writer.showText(QUOTE);
                writer.endText();
            }
            pdf.save(bytes);
            return bytes.toByteArray();
        }
    }
}
