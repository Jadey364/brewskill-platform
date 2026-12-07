package edu.hcmute.brewskill.practice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.hcmute.brewskill.identity.IdentityTestInitializer;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.service.AuthenticationCompletion;
import edu.hcmute.brewskill.practice.config.PracticeMediaProperties;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class PracticeIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate jdbc;
    @Autowired UserRepository users;
    @Autowired AuthenticationCompletion completion;
    @Autowired PracticeMediaProperties mediaProperties;

    private String barista;
    private Long baristaId;
    private String trainer;
    private long programId;
    private Long trainerId;
    private long skillId;
    private long criterionId;

    static byte[] jpg() {
        byte[] data = new byte[64];
        data[0] = (byte) 0xFF;
        data[1] = (byte) 0xD8;
        data[2] = (byte) 0xFF;
        data[3] = (byte) 0xE0;
        return data;
    }

    static byte[] mp4() {
        byte[] data = new byte[64];
        data[3] = 0x20;
        data[4] = 'f';
        data[5] = 't';
        data[6] = 'y';
        data[7] = 'p';
        data[8] = 'i';
        data[9] = 's';
        data[10] = 'o';
        data[11] = 'm';
        return data;
    }

    String token(Role role) {
        User user =
                users.saveAndFlush(
                        User.passwordUser(
                                "uc04." + UUID.randomUUID(),
                                null,
                                "UC04 test",
                                "unused-test-hash",
                                Set.of(role)));
        if (role == Role.BARISTA) baristaId = user.getId();
        if (role == Role.TRAINER) trainerId = user.getId();
        return completion.complete(user.getId(), user.getAuthorizationVersion()).accessToken();
    }

    @BeforeEach
    void setup() throws Exception {
        jdbc.update("DELETE FROM criterion_scores");
        jdbc.update("DELETE FROM assessments");
        jdbc.update("DELETE FROM practice_evidence");
        jdbc.update("DELETE FROM analytics");
        jdbc.update("DELETE FROM training_materials");
        jdbc.update("DELETE FROM training_assignment_notices");
        jdbc.update("DELETE FROM training_program_enrollments");
        jdbc.update("DELETE FROM training_program_skills");
        jdbc.update("DELETE FROM training_programs");

        jdbc.update("DELETE FROM competency_criteria");
        jdbc.update("DELETE FROM competency_skills");
        jdbc.update("DELETE FROM competency_groups");
        if (Files.exists(mediaProperties.directory()))
            try (var files = Files.list(mediaProperties.directory())) {
                for (Path path : files.toList()) Files.delete(path);
            }
        barista = token(Role.BARISTA);
        trainer = token(Role.TRAINER);
        jdbc.update("INSERT INTO competency_groups(name) VALUES ('UC04 group')");
        Long groupId =
                jdbc.queryForObject(
                        "SELECT id FROM competency_groups WHERE name='UC04 group'", Long.class);
        jdbc.update(
                "INSERT INTO competency_skills(group_id,name,scoring_scale) VALUES (?, 'Dosing', 'ZERO_TO_HUNDRED')",
                groupId);
        skillId =
                jdbc.queryForObject(
                        "SELECT id FROM competency_skills WHERE name='Dosing'", Long.class);
        jdbc.update(
                "INSERT INTO competency_criteria(skill_id,name,position) VALUES (?, 'Dose accuracy', 0)",
                skillId);
        criterionId =
                jdbc.queryForObject(
                        "SELECT id FROM competency_criteria WHERE skill_id=?", Long.class, skillId);
        var program =
                mvc.perform(
                                post("/api/training-programs")
                                        .contextPath("/api")
                                        .header("Authorization", "Bearer " + trainer)
                                        .contentType("application/json")
                                        .content(
                                                mapper.writeValueAsString(
                                                        java.util.Map.of(
                                                                "name",
                                                                "Practice media fixture",
                                                                "startDate",
                                                                java.time.LocalDate.now(
                                                                                java.time.ZoneOffset
                                                                                        .UTC)
                                                                        .toString(),
                                                                "targetDate",
                                                                java.time.LocalDate.now(
                                                                                java.time.ZoneOffset
                                                                                        .UTC)
                                                                        .plusDays(7)
                                                                        .toString(),
                                                                "assignedTrainerId",
                                                                trainerId,
                                                                "skillIds",
                                                                List.of(skillId),
                                                                "baristaIds",
                                                                List.of(baristaId)))))
                        .andReturn();
        programId = data(program, 201).path("id").asLong();
    }

    @AfterEach
    void cleanup() throws Exception {
        jdbc.update("DELETE FROM criterion_scores");
        jdbc.update("DELETE FROM assessments");
        jdbc.update("DELETE FROM practice_evidence");
        jdbc.update("DELETE FROM analytics");
        jdbc.update("DELETE FROM training_materials");
        jdbc.update("DELETE FROM training_assignment_notices");
        jdbc.update("DELETE FROM training_program_enrollments");
        jdbc.update("DELETE FROM training_program_skills");
        jdbc.update("DELETE FROM training_programs");

        jdbc.update("DELETE FROM competency_criteria");
        jdbc.update("DELETE FROM competency_skills");
        jdbc.update("DELETE FROM competency_groups");
        jdbc.update("DELETE FROM users WHERE username LIKE 'uc04.%'");
        if (Files.exists(mediaProperties.directory()))
            try (var files = Files.list(mediaProperties.directory())) {
                for (Path path : files.toList()) Files.delete(path);
            }
    }

    MvcResult upload(String path, String token, byte[] content, String type, String filename)
            throws Exception {
        MockHttpServletRequestBuilder request =
                multipart("/api" + path)
                        .file(new MockMultipartFile("file", filename, type, content))
                        .param("skillId", String.valueOf(skillId))
                        .param("programId", String.valueOf(programId))
                        .param("notes", "Practice notes")
                        .contextPath("/api")
                        .servletPath(path);
        if (token != null) request.header("Authorization", "Bearer " + token);
        return mvc.perform(request).andReturn();
    }

    JsonNode data(MvcResult result, int expected) throws Exception {
        assertThat(result.getResponse().getStatus())
                .as(result.getResponse().getContentAsString())
                .isEqualTo(expected);
        return mapper.readTree(result.getResponse().getContentAsString()).path("data");
    }

    @Test
    void baristaUploadsJpgAndTrainerReviewsPendingMedia() throws Exception {
        JsonNode created =
                data(upload("/practice/evidence", barista, jpg(), "image/jpeg", "dose.jpg"), 201);
        assertThat(created.path("status").asText()).isEqualTo("PENDING");
        assertThat(created.path("mediaUrl").asText()).startsWith("/practice/evidence/");
        long id = created.path("id").asLong();

        MvcResult pending =
                mvc.perform(
                                get("/api/practice/pending")
                                        .contextPath("/api")
                                        .header("Authorization", "Bearer " + trainer))
                        .andReturn();
        assertThat(data(pending, 200).get(0).path("mediaUrl").asText()).contains("/media");

        MvcResult media =
                mvc.perform(
                                get("/api/practice/evidence/" + id + "/media")
                                        .contextPath("/api")
                                        .header("Authorization", "Bearer " + trainer))
                        .andReturn();
        assertThat(media.getResponse().getStatus()).isEqualTo(200);
        assertThat(media.getResponse().getContentType()).isEqualTo("image/jpeg");
        assertThat(media.getResponse().getContentAsByteArray()).isEqualTo(jpg());

        MvcResult owner =
                mvc.perform(
                                get("/api/practice/evidence/" + id + "/media")
                                        .contextPath("/api")
                                        .header("Authorization", "Bearer " + barista))
                        .andReturn();
        assertThat(owner.getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void mp4UploadIsAcceptedAndOtherBaristaCannotReadMedia() throws Exception {
        JsonNode created =
                data(upload("/practice/evidence", barista, mp4(), "video/mp4", "pull.mp4"), 201);
        String other = token(Role.BARISTA);
        mvc.perform(
                        get("/api/practice/evidence/" + created.path("id").asLong() + "/media")
                                .contextPath("/api")
                                .header("Authorization", "Bearer " + other))
                .andExpect(status().isForbidden());
    }

    @Test
    void missingInvalidAndOversizedFilesAreRejectedWithReportMessages() throws Exception {
        MvcResult missing =
                mvc.perform(
                                multipart("/api/practice/evidence")
                                        .param("skillId", String.valueOf(skillId))
                                        .param("programId", String.valueOf(programId))
                                        .contextPath("/api")
                                        .header("Authorization", "Bearer " + barista))
                        .andReturn();
        assertThat(missing.getResponse().getStatus()).isEqualTo(400);
        assertThat(missing.getResponse().getContentAsString())
                .contains("Please select a file to upload.");

        MvcResult wrongType =
                upload("/practice/evidence", barista, "not media".getBytes(), "image/png", "x.png");
        assertThat(wrongType.getResponse().getStatus()).isEqualTo(413);
        assertThat(wrongType.getResponse().getContentAsString())
                .contains("Invalid file type or file size exceeds the allowed limit.");

        MvcResult mismatch = upload("/practice/evidence", barista, mp4(), "image/jpeg", "fake.jpg");
        assertThat(mismatch.getResponse().getStatus()).isEqualTo(413);

        MvcResult oversized =
                upload(
                        "/practice/evidence",
                        barista,
                        new byte[50 * 1024 * 1024 + 1],
                        "image/jpeg",
                        "big.jpg");
        assertThat(oversized.getResponse().getStatus()).isEqualTo(413);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM practice_evidence", Long.class))
                .isZero();
    }

    @Test
    void draftLifecycleSaveEditSubmitAndDeleteRemovesFiles() throws Exception {
        JsonNode draft =
                data(upload("/practice/drafts", barista, jpg(), "image/jpeg", "d.jpg"), 201);
        assertThat(draft.path("status").asText()).isEqualTo("DRAFT");
        long id = draft.path("id").asLong();
        String oldKey =
                jdbc.queryForObject(
                        "SELECT media_key FROM practice_evidence WHERE id=?", String.class, id);

        MvcResult edit =
                mvc.perform(
                                multipart("/api/practice/drafts/" + id)
                                        .file(
                                                new MockMultipartFile(
                                                        "file", "new.mp4", "video/mp4", mp4()))
                                        .param("notes", "Updated")
                                        .with(
                                                request -> {
                                                    request.setMethod("PUT");
                                                    return request;
                                                })
                                        .contextPath("/api")
                                        .header("Authorization", "Bearer " + barista))
                        .andReturn();
        assertThat(data(edit, 200).path("mediaType").asText()).isEqualTo("video/mp4");
        assertThat(Files.exists(mediaProperties.directory().resolve(oldKey))).isFalse();

        MvcResult submitted =
                mvc.perform(
                                post("/api/practice/drafts/" + id + "/submit")
                                        .param("programId", String.valueOf(programId))
                                        .contextPath("/api")
                                        .header("Authorization", "Bearer " + barista))
                        .andReturn();
        assertThat(data(submitted, 200).path("status").asText()).isEqualTo("PENDING");
        assertThat(data(submitted, 200).path("submissionDate").asText()).isNotBlank();

        JsonNode second =
                data(upload("/practice/drafts", barista, jpg(), "image/jpeg", "d2.jpg"), 201);
        long secondId = second.path("id").asLong();
        String secondKey =
                jdbc.queryForObject(
                        "SELECT media_key FROM practice_evidence WHERE id=?",
                        String.class,
                        secondId);
        mvc.perform(
                        delete("/api/practice/drafts/" + secondId)
                                .contextPath("/api")
                                .header("Authorization", "Bearer " + barista))
                .andExpect(status().isOk());
        assertThat(Files.exists(mediaProperties.directory().resolve(secondKey))).isFalse();
        assertThat(
                        jdbc.queryForObject(
                                "SELECT count(*) FROM practice_evidence WHERE id=?",
                                Long.class,
                                secondId))
                .isZero();
    }

    @Test
    void roleAndOwnershipBoundariesAreEnforced() throws Exception {
        assertThat(
                        upload("/practice/evidence", trainer, jpg(), "image/jpeg", "t.jpg")
                                .getResponse()
                                .getStatus())
                .isEqualTo(403);
        mvc.perform(
                        get("/api/practice/pending")
                                .contextPath("/api")
                                .header("Authorization", "Bearer " + barista))
                .andExpect(status().isForbidden());
        mvc.perform(
                        get("/api/practice/history")
                                .contextPath("/api")
                                .header("Authorization", "Bearer " + trainer))
                .andExpect(status().isForbidden());
        JsonNode draft =
                data(upload("/practice/drafts", barista, jpg(), "image/jpeg", "d.jpg"), 201);
        String other = token(Role.BARISTA);
        mvc.perform(
                        delete("/api/practice/drafts/" + draft.path("id").asLong())
                                .contextPath("/api")
                                .header("Authorization", "Bearer " + other))
                .andExpect(status().isNotFound());
    }

    @Test
    void uploadedEvidenceFlowsThroughAssessmentIntoAnalytics() throws Exception {
        JsonNode created =
                data(upload("/practice/evidence", barista, mp4(), "video/mp4", "shot.mp4"), 201);
        String body =
                mapper.writeValueAsString(
                        java.util.Map.of(
                                "evidenceId",
                                created.path("id").asLong(),
                                "totalScore",
                                90.0,
                                "feedback",
                                "Good",
                                "criterionScores",
                                List.of(
                                        java.util.Map.of(
                                                "criterionId", criterionId, "scoreValue", 90.0))));
        mvc.perform(
                        post("/api/assessments/submit")
                                .contextPath("/api")
                                .header("Authorization", "Bearer " + trainer)
                                .contentType("application/json")
                                .content(body))
                .andExpect(status().isCreated());
        assertThat(
                        jdbc.queryForObject(
                                "SELECT status FROM practice_evidence WHERE id=?",
                                String.class,
                                created.path("id").asLong()))
                .isEqualTo("ASSESSED");
        assertThat(
                        jdbc.queryForObject(
                                "SELECT competency_score FROM analytics WHERE user_id=?",
                                Double.class,
                                baristaId))
                .isEqualTo(90.0);
        JsonNode history =
                data(
                        mvc.perform(
                                        get("/api/practice/history")
                                                .contextPath("/api")
                                                .header("Authorization", "Bearer " + barista))
                                .andReturn(),
                        200);
        assertThat(history.get(0).path("status").asText()).isEqualTo("ASSESSED");
    }

    @Test
    void storedFileIsRemovedWhenTheDatabaseTransactionRollsBack() throws Exception {
        jdbc.execute(
                "CREATE FUNCTION reject_practice_fixture() RETURNS trigger LANGUAGE plpgsql"
                        + " AS $$ BEGIN RAISE EXCEPTION 'Practice rollback fixture' USING ERRCODE='23514';"
                        + " END $$");
        jdbc.execute(
                "CREATE TRIGGER reject_practice_fixture BEFORE INSERT ON practice_evidence"
                        + " FOR EACH ROW EXECUTE FUNCTION reject_practice_fixture()");
        try {
            assertThat(
                            upload("/practice/evidence", barista, jpg(), "image/jpeg", "r.jpg")
                                    .getResponse()
                                    .getStatus())
                    .isEqualTo(500);
            assertThat(jdbc.queryForObject("SELECT count(*) FROM practice_evidence", Long.class))
                    .isZero();
            try (var files = Files.list(mediaProperties.directory())) {
                assertThat(files.count()).isZero();
            }
        } finally {
            jdbc.execute("DROP TRIGGER reject_practice_fixture ON practice_evidence");
            jdbc.execute("DROP FUNCTION reject_practice_fixture()");
        }
    }
}
