package edu.hcmute.brewskill.analytics;

import static org.assertj.core.api.Assertions.assertThat;

import edu.hcmute.brewskill.identity.IdentityTestInitializer;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.entity.User;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class AnalyticsIntegrationTest {

    private static final String PASSWORD = "uc06-test-password";

    @Autowired private TestRestTemplate rest;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private PasswordEncoder encoder;
    @Autowired private UserRepository users;

    private long barista1;
    private long barista2;
    private long trainer1;
    private long trainer2;
    private long manager;
    private long group;
    private long skillA;
    private long skillB;
    private long criterionA1;
    private long criterionA2;
    private long criterionB1;
    private long program;

    @BeforeEach
    void seed() {
        truncateFixture();
        barista1 = account("uc06.barista1", "BARISTA");
        barista2 = account("uc06.barista2", "BARISTA");
        trainer1 = account("uc06.trainer1", "TRAINER");
        trainer2 = account("uc06.trainer2", "TRAINER");
        manager = account("uc06.manager", "MANAGER");
        account("uc06.admin", "ADMIN");

        group =
                jdbc.queryForObject(
                        "INSERT INTO competency_groups (name, description) VALUES ('UC06 Espresso','') RETURNING id",
                        Long.class);
        skillA = skill("Dosing", "ONE_TO_FIVE");
        skillB = skill("Milk Texturing", "ONE_TO_FIVE");
        criterionA1 = criterion(skillA, "Dose Accuracy", 0);
        criterionA2 = criterion(skillA, "Distribution", 1);
        criterionB1 = criterion(skillB, "Texture", 0);

        program =
                jdbc.queryForObject(
                        "INSERT INTO training_programs (name, description, target_date, created_by_id,"
                                + " assigned_trainer_id, status, version, created_at, updated_at)"
                                + " VALUES ('UC06 Program','', DATE '2026-12-20', ?, ?, 'ACTIVE', 0, NOW(), NOW()) RETURNING id",
                        Long.class,
                        manager,
                        trainer1);
        jdbc.update(
                "INSERT INTO training_program_skills (program_id, skill_id, linked_at)"
                        + " VALUES (?,?,NOW())",
                program,
                skillA);
        jdbc.update(
                "INSERT INTO training_program_enrollments (program_id, barista_id, assigned_by_id,"
                        + " assigned_at, activation_version) VALUES (?,?,?,NOW(),0)",
                program,
                barista1,
                manager);

        // Older assessment for skill A (raw mean 2/5 -> 40), newer (4/5 -> 80); B = 3/5
        // -> 60.
        assessment(
                skillA,
                "2026-10-05T10:00:00Z",
                40.0,
                new long[] {criterionA1, criterionA2},
                new double[] {1, 3});
        assessment(
                skillA,
                "2026-11-05T10:00:00Z",
                80.0,
                new long[] {criterionA1, criterionA2},
                new double[] {4, 4});
        assessment(
                skillB, "2026-11-06T10:00:00Z", 60.0, new long[] {criterionB1}, new double[] {3});
    }

    /**
     * The Testcontainers database is shared with every other integration test class. V10/V11
     * declare ON DELETE RESTRICT from training_program_enrollments.barista_id and
     * criterion_scores.criterion_id, so leaving this fixture committed would make the next class's
     * users.deleteAll() / DELETE FROM competency_criteria fail. Remove only this class's own
     * fixture after every test, including failed ones.
     */
    @AfterEach
    void cleanUp() {
        truncateFixture();
    }

    private void truncateFixture() {
        jdbc.execute(
                "TRUNCATE TABLE users, competency_groups, training_programs, practice_evidence,"
                        + " assessments, criterion_scores CASCADE");
    }

    private long account(String username, String role) {
        return users.saveAndFlush(
                        User.passwordUser(
                                username,
                                null,
                                username,
                                encoder.encode(PASSWORD),
                                Set.of(Role.valueOf(role))))
                .getId();
    }

    private long skill(String name, String scale) {
        return jdbc.queryForObject(
                "INSERT INTO competency_skills (group_id, name, scoring_scale) VALUES (?,?,?) RETURNING id",
                Long.class,
                group,
                name,
                scale);
    }

    private long criterion(long skillId, String name, int position) {
        return jdbc.queryForObject(
                "INSERT INTO competency_criteria (skill_id, name, position) VALUES (?,?,?) RETURNING id",
                Long.class,
                skillId,
                name,
                position);
    }

    private void assessment(
            long skillId, String date, double total, long[] criteria, double[] scores) {
        long evidence =
                jdbc.queryForObject(
                        "INSERT INTO practice_evidence (barista_id, skill_id, file_url, notes, status)"
                                + " VALUES (?,?,'https://example.test/e','', 'ASSESSED') RETURNING id",
                        Long.class,
                        barista1,
                        skillId);
        long assessment =
                jdbc.queryForObject(
                        "INSERT INTO assessments (evidence_id, barista_id, trainer_id, total_score, feedback,"
                                + " assessment_date) VALUES (?,?,?,?, '', ?::timestamptz) RETURNING id",
                        Long.class,
                        evidence,
                        barista1,
                        trainer1,
                        total,
                        date);
        for (int i = 0; i < criteria.length; i++) {
            jdbc.update(
                    "INSERT INTO criterion_scores (assessment_id, criterion_id, score_value) VALUES (?,?,?)",
                    assessment,
                    criteria[i],
                    scores[i]);
        }
    }

    /** All Set-Cookie values, matched case-insensitively (header case varies by client). */
    private List<String> setCookies(HttpHeaders headers) {
        return headers.entrySet().stream()
                .filter(entry -> HttpHeaders.SET_COOKIE.equalsIgnoreCase(entry.getKey()))
                .flatMap(entry -> entry.getValue().stream())
                .toList();
    }

    @SuppressWarnings("unchecked")
    private String token(String username) {
        ResponseEntity<Map> csrf = rest.getForEntity("/auth/csrf", Map.class);
        assertThat(csrf.getStatusCode().value())
                .as(
                        "GET /api/auth/csrf -> %s; headers=%s; body=%s",
                        csrf.getStatusCode(), csrf.getHeaders(), csrf.getBody())
                .isEqualTo(200);

        List<String> cookies = setCookies(csrf.getHeaders());
        assertThat(cookies)
                .as("CSRF response must set a cookie; headers=%s", csrf.getHeaders())
                .isNotEmpty();
        String csrfCookie =
                cookies.stream()
                        .map(value -> value.split(";")[0])
                        .filter(value -> value.startsWith("XSRF-TOKEN="))
                        .findFirst()
                        .orElseThrow(
                                () -> new AssertionError("No XSRF-TOKEN cookie in " + cookies));

        Map<String, Object> csrfData = (Map<String, Object>) csrf.getBody().get("data");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add(HttpHeaders.COOKIE, csrfCookie);
        headers.set((String) csrfData.get("headerName"), (String) csrfData.get("token"));

        ResponseEntity<Map> login =
                rest.exchange(
                        "/auth/login",
                        HttpMethod.POST,
                        new HttpEntity<>(
                                Map.of("identifier", username, "password", PASSWORD), headers),
                        Map.class);
        assertThat(login.getStatusCode().value())
                .as(
                        "POST /api/auth/login for %s -> %s; body=%s",
                        username, login.getStatusCode(), login.getBody())
                .isEqualTo(200);

        Map<String, Object> loginData = (Map<String, Object>) login.getBody().get("data");
        String accessToken = (String) loginData.get("accessToken");
        assertThat(accessToken)
                .as("Completed login must return an access token; data=%s", loginData)
                .isNotBlank();
        return accessToken;
    }

    private ResponseEntity<Map> get(String path, String token) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange(path, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> data(ResponseEntity<Map> response, int status) {
        assertThat(response.getStatusCode().value()).isEqualTo(status);
        return (Map<String, Object>) response.getBody().get("data");
    }

    @Test
    @SuppressWarnings("unchecked")
    void baristaProfileUsesLatestAssessmentPerSkillAndLockedEqualWeightPolicy() {
        Map<String, Object> profile =
                data(get("/analytics/my-profile", token("uc06.barista1")), 200);
        assertThat(profile.get("hasData")).isEqualTo(true);
        assertThat(((Number) profile.get("overallScore")).doubleValue()).isEqualTo(70.0);
        assertThat(((Number) profile.get("targetScore")).doubleValue()).isEqualTo(80.0);
        assertThat(((Number) profile.get("assessedSkillCount")).intValue()).isEqualTo(2);
        assertThat(((Number) profile.get("skillGapCount")).intValue()).isEqualTo(1);
        List<Map<String, Object>> skills = (List<Map<String, Object>>) profile.get("skills");
        assertThat(skills)
                .extracting(s -> ((Number) s.get("score")).doubleValue())
                .containsExactly(80.0, 60.0); // Dosing latest=80 (not the older 40), Milk=60
        List<Map<String, Object>> gaps = (List<Map<String, Object>>) profile.get("gaps");
        assertThat(gaps).hasSize(1);
        assertThat(gaps.get(0).get("skillName")).isEqualTo("Milk Texturing");
        assertThat(((Number) gaps.get(0).get("gap")).doubleValue()).isEqualTo(20.0);
        List<Map<String, Object>> history = (List<Map<String, Object>>) profile.get("history");
        assertThat(history).extracting(h -> h.get("period")).containsExactly("2026-10", "2026-11");
        assertThat(((Number) history.get(0).get("score")).doubleValue()).isEqualTo(40.0);
        assertThat(((Number) history.get(1).get("score")).doubleValue()).isEqualTo(70.0);
    }

    @Test
    void dateFiltersSelectAssessmentsByUtcCalendarBounds() {
        String token = token("uc06.barista1");
        Map<String, Object> october = data(get("/analytics/my-profile?to=2026-10-31", token), 200);
        assertThat(((Number) october.get("overallScore")).doubleValue()).isEqualTo(40.0);
        Map<String, Object> november =
                data(get("/analytics/my-profile?from=2026-11-01", token), 200);
        assertThat(((Number) november.get("overallScore")).doubleValue()).isEqualTo(70.0);
        assertThat(
                        get("/analytics/my-profile?from=2026-11-02&to=2026-11-01", token)
                                .getStatusCode()
                                .value())
                .isEqualTo(400);
        assertThat(get("/analytics/my-profile?userId=1", token).getStatusCode().value())
                .isEqualTo(400);
    }

    @Test
    void programFilterRestrictsSkillsAndRequiresOwnActiveEnrollment() {
        Map<String, Object> filtered =
                data(
                        get("/analytics/my-profile?programId=" + program, token("uc06.barista1")),
                        200);
        assertThat(((Number) filtered.get("assessedSkillCount")).intValue()).isEqualTo(1);
        assertThat(((Number) filtered.get("overallScore")).doubleValue()).isEqualTo(80.0);
        assertThat(
                        get("/analytics/my-profile?programId=" + program, token("uc06.barista2"))
                                .getStatusCode()
                                .value())
                .isEqualTo(404);
    }

    @Test
    void noCompletedAssessmentReturnsTheHonestEmptyProfile() {
        Map<String, Object> profile =
                data(get("/analytics/my-profile", token("uc06.barista2")), 200);
        assertThat(profile.get("hasData")).isEqualTo(false);
        assertThat(profile.get("overallScore")).isNull();
        assertThat((List<?>) profile.get("skills")).isEmpty();
        assertThat((List<?>) profile.get("gaps")).isEmpty();
    }

    @Test
    @SuppressWarnings("unchecked")
    void trainerDirectoryAndProfileStayInsideAssignedScope() {
        String assigned = token("uc06.trainer1");
        Map<String, Object> page = data(get("/analytics/baristas?page=0&size=50", assigned), 200);
        assertThat(((Number) page.get("totalElements")).intValue()).isEqualTo(1);
        List<Map<String, Object>> items = (List<Map<String, Object>>) page.get("items");
        assertThat(items.get(0).get("status")).isEqualTo("NEEDS_PRACTICE");
        assertThat(data(get("/analytics/baristas/" + barista1, assigned), 200).get("baristaName"))
                .isEqualTo("uc06.barista1");
        assertThat(data(get("/analytics/overview", assigned), 200).get("assessedBaristaCount"))
                .isEqualTo(1);

        String peer = token("uc06.trainer2");
        assertThat(get("/analytics/baristas/" + barista1, peer).getStatusCode().value())
                .isEqualTo(404);
        assertThat(
                        get("/analytics/baristas/" + barista1 + "?programId=" + program, peer)
                                .getStatusCode()
                                .value())
                .isEqualTo(404);
        Map<String, Object> emptyPage = data(get("/analytics/baristas", peer), 200);
        assertThat(((Number) emptyPage.get("totalElements")).intValue()).isEqualTo(0);
    }

    @Test
    void managerSeesTheSingleStoreDataset() {
        Map<String, Object> overview = data(get("/analytics/overview", token("uc06.manager")), 200);
        assertThat(((Number) overview.get("baristaCount")).intValue()).isEqualTo(2);
        assertThat(((Number) overview.get("assessedBaristaCount")).intValue()).isEqualTo(1);
        assertThat(((Number) overview.get("averageScore")).doubleValue()).isEqualTo(70.0);
        assertThat(((Number) overview.get("skillGapCount")).intValue()).isEqualTo(1);
        assertThat(
                        data(get("/analytics/baristas/" + barista2, token("uc06.manager")), 200)
                                .get("hasData"))
                .isEqualTo(false);
    }

    @Test
    void roleAndAuthenticationBoundariesAreEnforced() {
        assertThat(get("/analytics/my-profile", null).getStatusCode().value()).isEqualTo(401);
        assertThat(get("/analytics/baristas", token("uc06.barista1")).getStatusCode().value())
                .isEqualTo(403);
        assertThat(get("/analytics/my-profile", token("uc06.trainer1")).getStatusCode().value())
                .isEqualTo(403);
        assertThat(get("/analytics/overview", token("uc06.admin")).getStatusCode().value())
                .isEqualTo(403);
        assertThat(get("/analytics/baristas/abc", token("uc06.manager")).getStatusCode().value())
                .isEqualTo(403);
        assertThat(get("/analytics/baristas/0", token("uc06.manager")).getStatusCode().value())
                .isEqualTo(400);
    }

    @Test
    @SuppressWarnings("unchecked")
    void recommendationsMirrorGapsWithDeterministicPriorityAndScope() {
        Map<String, Object> mine =
                data(get("/recommendations/my-recommendations", token("uc06.barista1")), 200);
        List<Map<String, Object>> items = (List<Map<String, Object>>) mine.get("items");
        assertThat(items).hasSize(1);
        assertThat(items.get(0).get("skillName")).isEqualTo("Milk Texturing");
        assertThat(items.get(0).get("priority")).isEqualTo("HIGH");
        assertThat(((Number) items.get(0).get("gap")).doubleValue()).isEqualTo(20.0);
        assertThat(
                        data(
                                        get(
                                                "/recommendations/baristas/" + barista1,
                                                token("uc06.trainer1")),
                                        200)
                                .get("items"))
                .isEqualTo(items);
        assertThat(
                        get("/recommendations/baristas/" + barista1, token("uc06.trainer2"))
                                .getStatusCode()
                                .value())
                .isEqualTo(404);
        assertThat(
                        data(
                                        get(
                                                "/recommendations/my-recommendations",
                                                token("uc06.barista2")),
                                        200)
                                .get("hasData"))
                .isEqualTo(false);
    }
}
