package edu.hcmute.brewskill.training.dao;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CompetencyUsageQueries {
    private final NamedParameterJdbcTemplate jdbc;

    public CompetencyUsageQueries(JdbcTemplate jdbc) {
        this.jdbc = new NamedParameterJdbcTemplate(jdbc);
    }

    public Map<Long, edu.hcmute.brewskill.training.dto.CompetencyUsage> read(Collection<Long> ids) {
        Map<Long, edu.hcmute.brewskill.training.dto.CompetencyUsage> result = new HashMap<>();
        jdbc.query(
                """
                WITH programs AS (
                    SELECT l.skill_id, count(DISTINCT l.program_id) AS total,
                        count(DISTINCT l.program_id) FILTER (WHERE l.removed_at IS NULL AND p.status='ACTIVE') AS active
                    FROM training_program_skills l JOIN training_programs p ON p.id=l.program_id
                    WHERE l.skill_id IN (:ids) GROUP BY l.skill_id
                ), resources AS (
                    SELECT skill_id, count(DISTINCT resource_id) AS total
                    FROM learning_resource_skills WHERE skill_id IN (:ids) GROUP BY skill_id
                )
                SELECT skill_id, coalesce(programs.total,0), coalesce(programs.active,0), coalesce(resources.total,0)
                FROM programs FULL JOIN resources USING (skill_id)
                """,
                Map.of("ids", ids),
                (org.springframework.jdbc.core.RowCallbackHandler)
                        rs ->
                                result.put(
                                        rs.getLong(1),
                                        new edu.hcmute.brewskill.training.dto.CompetencyUsage(
                                                rs.getLong(2), rs.getLong(3), rs.getLong(4))));
        return Map.copyOf(result);
    }
}
