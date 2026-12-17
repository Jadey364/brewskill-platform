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
                "select l.skill_id,count(distinct l.program_id),count(distinct l.program_id) filter (where l.removed_at is null and p.status='ACTIVE') from training_program_skills l join training_programs p on p.id=l.program_id where l.skill_id in (:ids) group by l.skill_id",
                Map.of("ids", ids),
                (org.springframework.jdbc.core.RowCallbackHandler)
                        rs ->
                                result.put(
                                        rs.getLong(1),
                                        new edu.hcmute.brewskill.training.dto.CompetencyUsage(
                                                rs.getLong(2), rs.getLong(3))));
        return Map.copyOf(result);
    }
}
