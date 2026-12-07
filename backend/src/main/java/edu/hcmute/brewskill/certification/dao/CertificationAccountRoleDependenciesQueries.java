package edu.hcmute.brewskill.certification.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CertificationAccountRoleDependenciesQueries {
    private final JdbcTemplate jdbc;

    public CertificationAccountRoleDependenciesQueries(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean hasReferences(Long userId) {
        return Boolean.TRUE.equals(
                jdbc.queryForObject(
                        "select exists(select 1 from certificates where barista_id=? or issued_by_id=?) or exists(select 1 from analytics where user_id=?)",
                        Boolean.class,
                        userId,
                        userId,
                        userId));
    }
}
