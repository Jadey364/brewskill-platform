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
                        """
                        SELECT EXISTS(SELECT 1 FROM training_programs WHERE created_by_id=? OR assigned_trainer_id=?)
                            OR EXISTS(SELECT 1 FROM training_program_enrollments WHERE barista_id=? OR assigned_by_id=?)
                            OR EXISTS(SELECT 1 FROM learning_resources WHERE responsible_trainer_id=?)
                        """,
                        Boolean.class,
                        userId,
                        userId,
                        userId,
                        userId,
                        userId));
    }
}
