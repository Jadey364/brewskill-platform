package edu.hcmute.brewskill.assessment.dao;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CompetencyAssessmentQueries {
    private final JdbcTemplate jdbc;

    public CompetencyAssessmentQueries(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Map<Long, Long> read(Map<Long, List<Long>> mapping) {
        List<Long> skills = new ArrayList<>(), criteria = new ArrayList<>();
        mapping.forEach(
                (skill, ids) -> {
                    if (ids == null
                            || ids.size() > 100
                            || ids.stream().anyMatch(id -> id == null || id <= 0))
                        throw new IllegalArgumentException("Valid criterion IDs are required.");
                    ids.forEach(
                            id -> {
                                skills.add(skill);
                                criteria.add(id);
                            });
                });
        if (criteria.isEmpty()) return Map.of();
        Map<Long, Long> result = new HashMap<>();
        jdbc.query(
                connection -> {
                    var statement =
                            connection.prepareStatement(
                                    "select m.skill_id,count(distinct s.assessment_id) from unnest(?::bigint[],?::bigint[]) as m(skill_id,criterion_id) join criterion_scores s on s.criterion_id=m.criterion_id group by m.skill_id");
                    statement.setArray(1, connection.createArrayOf("bigint", skills.toArray()));
                    statement.setArray(2, connection.createArrayOf("bigint", criteria.toArray()));
                    return statement;
                },
                (org.springframework.jdbc.core.RowCallbackHandler)
                        rs -> result.put(rs.getLong(1), rs.getLong(2)));
        return Map.copyOf(result);
    }
}
