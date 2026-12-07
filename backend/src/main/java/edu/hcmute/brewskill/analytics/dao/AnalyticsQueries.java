package edu.hcmute.brewskill.analytics.dao;

import java.sql.Types;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Module-owned read-only scalar projections for UC-06. Joins assessment/evidence/competency/
 * training/identity tables via SQL only — no foreign JPA entity, DAO or ServiceImpl is imported.
 * This follows the established precedent of CertificateRepository (users + analytics) and
 * PracticeServiceImpl (native cross-module reads). Display identities are resolved separately
 * through the public TrainingIdentityCatalog facade.
 */
@Repository
public class AnalyticsQueries {
    private final NamedParameterJdbcTemplate jdbc;

    public AnalyticsQueries(JdbcTemplate jdbc) {
        this.jdbc = new NamedParameterJdbcTemplate(jdbc);
    }

    public record LatestAssessment(
            long baristaId, long skillId, long assessmentId, Instant assessedAt) {}

    public record CriterionValue(long assessmentId, double value) {}

    public record SkillRef(
            long skillId, long groupId, String groupName, String skillName, String scale) {}

    public record HistoryPoint(
            long baristaId, long assessmentId, Instant assessedAt, String scale, double avgScore) {}

    public record AssessmentCount(long baristaId, long count, Instant last) {}

    public record ProgramRef(long id, String name, long trainerId, String status) {}

    public record IdPage(List<Long> ids, long total) {}

    private static Instant instant(java.sql.ResultSet rs, String column)
            throws java.sql.SQLException {
        OffsetDateTime value = rs.getObject(column, OffsetDateTime.class);
        return value == null ? null : value.toInstant();
    }

    /** trainerId null = Manager scope (every BARISTA-role account). */
    private String scopeWhere() {
        return " FROM users u JOIN user_roles r ON r.user_id = u.id AND r.role = 'BARISTA'"
                + " WHERE (:trainerId IS NULL OR EXISTS (SELECT 1 FROM training_program_enrollments pe"
                + " JOIN training_programs p ON p.id = pe.program_id"
                + " WHERE pe.barista_id = u.id AND pe.removed_at IS NULL AND p.status = 'ACTIVE'"
                + " AND p.assigned_trainer_id = :trainerId))";
    }

    private MapSqlParameterSource scopeParams(Long trainerId) {
        return new MapSqlParameterSource().addValue("trainerId", trainerId, Types.BIGINT);
    }

    public List<Long> scopedBaristaIds(Long trainerId) {
        return jdbc.queryForList(
                "SELECT u.id" + scopeWhere() + " ORDER BY u.id",
                scopeParams(trainerId),
                Long.class);
    }

    public IdPage baristaPage(Long trainerId, String pattern, int page, int size) {
        String search =
                " AND (lower(u.full_name) LIKE :pattern ESCAPE '!'"
                        + " OR lower(coalesce(u.email, '')) LIKE :pattern ESCAPE '!')";
        MapSqlParameterSource params =
                scopeParams(trainerId)
                        .addValue("pattern", pattern)
                        .addValue("limit", size)
                        .addValue("offset", (long) page * size);
        Long total =
                jdbc.queryForObject("SELECT count(*)" + scopeWhere() + search, params, Long.class);
        List<Long> ids =
                jdbc.queryForList(
                        "SELECT u.id"
                                + scopeWhere()
                                + search
                                + " ORDER BY u.id LIMIT :limit OFFSET :offset",
                        params,
                        Long.class);
        return new IdPage(ids, total == null ? 0 : total);
    }

    public boolean isBarista(long userId) {
        Long count =
                jdbc.queryForObject(
                        "SELECT count(*) FROM users u JOIN user_roles r ON r.user_id = u.id"
                                + " WHERE u.id = :id AND r.role = 'BARISTA'",
                        new MapSqlParameterSource("id", userId),
                        Long.class);
        return count != null && count > 0;
    }

    public boolean trainerScopeContains(long trainerId, long baristaId) {
        Long count =
                jdbc.queryForObject(
                        "SELECT count(*) FROM training_program_enrollments pe"
                                + " JOIN training_programs p ON p.id = pe.program_id"
                                + " WHERE pe.barista_id = :baristaId AND pe.removed_at IS NULL"
                                + " AND p.status = 'ACTIVE' AND p.assigned_trainer_id = :trainerId",
                        new MapSqlParameterSource()
                                .addValue("baristaId", baristaId)
                                .addValue("trainerId", trainerId),
                        Long.class);
        return count != null && count > 0;
    }

    /** Latest completed assessment per (barista, skill); optional UTC bounds and skill set. */
    public List<LatestAssessment> latestAssessments(
            Collection<Long> baristaIds, Instant from, Instant to, List<Long> skillIds) {
        if (baristaIds.isEmpty() || (skillIds != null && skillIds.isEmpty())) return List.of();
        StringBuilder sql =
                new StringBuilder(
                        "SELECT DISTINCT ON (a.barista_id, e.skill_id)"
                                + " a.barista_id, e.skill_id, a.id AS assessment_id, a.assessment_date"
                                + " FROM assessments a JOIN practice_evidence e ON e.id = a.evidence_id"
                                + " WHERE a.barista_id IN (:ids)");
        MapSqlParameterSource params = new MapSqlParameterSource("ids", baristaIds);
        if (from != null) {
            sql.append(" AND a.assessment_date >= :from");
            params.addValue("from", OffsetDateTime.ofInstant(from, java.time.ZoneOffset.UTC));
        }
        if (to != null) {
            sql.append(" AND a.assessment_date < :to");
            params.addValue("to", OffsetDateTime.ofInstant(to, java.time.ZoneOffset.UTC));
        }
        if (skillIds != null) {
            sql.append(" AND e.skill_id IN (:skillIds)");
            params.addValue("skillIds", skillIds);
        }
        sql.append(" ORDER BY a.barista_id, e.skill_id, a.assessment_date DESC, a.id DESC");
        return jdbc.query(
                sql.toString(),
                params,
                (rs, i) ->
                        new LatestAssessment(
                                rs.getLong("barista_id"),
                                rs.getLong("skill_id"),
                                rs.getLong("assessment_id"),
                                instant(rs, "assessment_date")));
    }

    public List<CriterionValue> criterionValues(Collection<Long> assessmentIds) {
        if (assessmentIds.isEmpty()) return List.of();
        return jdbc.query(
                "SELECT assessment_id, score_value FROM criterion_scores WHERE assessment_id IN (:ids)",
                new MapSqlParameterSource("ids", assessmentIds),
                (rs, i) ->
                        new CriterionValue(
                                rs.getLong("assessment_id"), rs.getDouble("score_value")));
    }

    /** Includes archived definitions: historical assessment meaning is retained (UC-02 E02). */
    public List<SkillRef> skillRefs(Collection<Long> skillIds) {
        if (skillIds.isEmpty()) return List.of();
        return jdbc.query(
                "SELECT s.id, s.group_id, g.name AS group_name, s.name AS skill_name, s.scoring_scale"
                        + " FROM competency_skills s JOIN competency_groups g ON g.id = s.group_id"
                        + " WHERE s.id IN (:ids)",
                new MapSqlParameterSource("ids", skillIds),
                (rs, i) ->
                        new SkillRef(
                                rs.getLong("id"),
                                rs.getLong("group_id"),
                                rs.getString("group_name"),
                                rs.getString("skill_name"),
                                rs.getString("scoring_scale")));
    }

    /** Every matching assessment with its skill's mean raw criterion score (progress history). */
    public List<HistoryPoint> history(
            Collection<Long> baristaIds, Instant from, Instant to, List<Long> skillIds) {
        if (baristaIds.isEmpty() || (skillIds != null && skillIds.isEmpty())) return List.of();
        StringBuilder sql =
                new StringBuilder(
                        "SELECT a.barista_id, a.id AS assessment_id, a.assessment_date,"
                                + " s.scoring_scale, AVG(cs.score_value) AS avg_score"
                                + " FROM assessments a"
                                + " JOIN practice_evidence e ON e.id = a.evidence_id"
                                + " JOIN competency_skills s ON s.id = e.skill_id"
                                + " JOIN criterion_scores cs ON cs.assessment_id = a.id"
                                + " WHERE a.barista_id IN (:ids)");
        MapSqlParameterSource params = new MapSqlParameterSource("ids", baristaIds);
        if (from != null) {
            sql.append(" AND a.assessment_date >= :from");
            params.addValue("from", OffsetDateTime.ofInstant(from, java.time.ZoneOffset.UTC));
        }
        if (to != null) {
            sql.append(" AND a.assessment_date < :to");
            params.addValue("to", OffsetDateTime.ofInstant(to, java.time.ZoneOffset.UTC));
        }
        if (skillIds != null) {
            sql.append(" AND e.skill_id IN (:skillIds)");
            params.addValue("skillIds", skillIds);
        }
        sql.append(
                " GROUP BY a.barista_id, a.id, a.assessment_date, s.scoring_scale"
                        + " ORDER BY a.assessment_date, a.id");
        return jdbc.query(
                sql.toString(),
                params,
                (rs, i) ->
                        new HistoryPoint(
                                rs.getLong("barista_id"),
                                rs.getLong("assessment_id"),
                                instant(rs, "assessment_date"),
                                rs.getString("scoring_scale"),
                                rs.getDouble("avg_score")));
    }

    public List<AssessmentCount> assessmentCounts(Collection<Long> baristaIds) {
        if (baristaIds.isEmpty()) return List.of();
        return jdbc.query(
                "SELECT barista_id, count(*) AS n, MAX(assessment_date) AS last"
                        + " FROM assessments WHERE barista_id IN (:ids) GROUP BY barista_id",
                new MapSqlParameterSource("ids", baristaIds),
                (rs, i) ->
                        new AssessmentCount(
                                rs.getLong("barista_id"), rs.getLong("n"), instant(rs, "last")));
    }

    public Optional<ProgramRef> program(long programId) {
        return jdbc
                .query(
                        "SELECT id, name, assigned_trainer_id, status FROM training_programs WHERE id = :id",
                        new MapSqlParameterSource("id", programId),
                        (rs, i) ->
                                new ProgramRef(
                                        rs.getLong("id"),
                                        rs.getString("name"),
                                        rs.getLong("assigned_trainer_id"),
                                        rs.getString("status")))
                .stream()
                .findFirst();
    }

    public boolean activeEnrollment(long programId, long baristaId) {
        Long count =
                jdbc.queryForObject(
                        "SELECT count(*) FROM training_program_enrollments"
                                + " WHERE program_id = :programId AND barista_id = :baristaId AND removed_at IS NULL",
                        new MapSqlParameterSource()
                                .addValue("programId", programId)
                                .addValue("baristaId", baristaId),
                        Long.class);
        return count != null && count > 0;
    }

    public List<Long> programSkillIds(long programId) {
        return jdbc.queryForList(
                "SELECT skill_id FROM training_program_skills"
                        + " WHERE program_id = :id AND removed_at IS NULL ORDER BY id",
                new MapSqlParameterSource("id", programId),
                Long.class);
    }
}
