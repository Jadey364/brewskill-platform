package edu.hcmute.brewskill.practice.dao;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CompetencyEvidenceQueries {
    private final NamedParameterJdbcTemplate jdbc;

    public CompetencyEvidenceQueries(JdbcTemplate jdbc) {
        this.jdbc = new NamedParameterJdbcTemplate(jdbc);
    }

    public Map<Long, edu.hcmute.brewskill.practice.dto.EvidenceUsage> read(Collection<Long> ids) {
        Map<Long, edu.hcmute.brewskill.practice.dto.EvidenceUsage> result = new HashMap<>();
        jdbc.query(
                "select skill_id,count(*),count(*) filter (where status='PENDING') from practice_evidence where skill_id in (:ids) group by skill_id",
                Map.of("ids", ids),
                (org.springframework.jdbc.core.RowCallbackHandler)
                        rs ->
                                result.put(
                                        rs.getLong(1),
                                        new edu.hcmute.brewskill.practice.dto.EvidenceUsage(
                                                rs.getLong(2), rs.getLong(3))));
        return Map.copyOf(result);
    }
}
