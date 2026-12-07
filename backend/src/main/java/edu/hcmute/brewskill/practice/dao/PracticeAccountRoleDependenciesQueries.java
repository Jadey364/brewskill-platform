package edu.hcmute.brewskill.practice.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PracticeAccountRoleDependenciesQueries {
    private final JdbcTemplate jdbc;

    public PracticeAccountRoleDependenciesQueries(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean hasReferences(Long userId) {
        return Boolean.TRUE.equals(
                jdbc.queryForObject(
                        "select exists(select 1 from practice_evidence where barista_id=?)",
                        Boolean.class,
                        userId));
    }
}
