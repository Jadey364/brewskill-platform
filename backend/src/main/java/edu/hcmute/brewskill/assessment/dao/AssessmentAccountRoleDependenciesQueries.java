package edu.hcmute.brewskill.assessment.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AssessmentAccountRoleDependenciesQueries {
    private final JdbcTemplate jdbc;

    public AssessmentAccountRoleDependenciesQueries(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean hasReferences(Long userId) {
        return Boolean.TRUE.equals(
                jdbc.queryForObject(
                        "select exists(select 1 from assessments where barista_id=? or trainer_id=?)",
                        Boolean.class,
                        userId,
                        userId));
    }
}
