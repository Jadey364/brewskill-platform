package edu.hcmute.brewskill.training.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TrainingAccountRoleDependenciesQueries {
    private final JdbcTemplate jdbc;

    public TrainingAccountRoleDependenciesQueries(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean hasReferences(Long userId) {
        return Boolean.TRUE.equals(
                jdbc.queryForObject(
                        "select exists(select 1 from training_programs where created_by_id=? or assigned_trainer_id=?) or exists(select 1 from training_program_enrollments where barista_id=? or assigned_by_id=?)",
                        Boolean.class,
                        userId,
                        userId,
                        userId,
                        userId));
    }
}
