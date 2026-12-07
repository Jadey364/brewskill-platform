package edu.hcmute.brewskill.identity.dao;

import edu.hcmute.brewskill.identity.dto.*;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdministrativeAuditLog {
    private final JdbcTemplate jdbc;
    private final Clock clock;

    public AdministrativeAuditLog(JdbcTemplate jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    public void append(
            Long actor,
            String actorName,
            Long target,
            String targetName,
            String action,
            String reason,
            String before,
            String after) {
        jdbc.update(
                "insert into administrative_audit_log(actor_id,actor_name,target_id,target_name,action,occurred_at,reason,before_value,after_value) values (?,?,?,?,?,?,?,?,?)",
                actor,
                actorName,
                target,
                targetName,
                action,
                Timestamp.from(clock.instant()),
                reason,
                before,
                after);
    }

    public AdministrativeAuditPage read(
            int page,
            int size,
            String search,
            String action,
            Long actor,
            Long target,
            Instant from,
            Instant to) {
        var args = new ArrayList<Object>();
        String where =
                " where (lower(actor_name) like ? escape '!' or lower(target_name) like ? escape '!' or lower(reason) like ? escape '!' or lower(actor_user.username) like ? escape '!' or lower(target_user.username) like ? escape '!')";
        String source =
                "administrative_audit_log log left join users actor_user on actor_user.id=log.actor_id left join users target_user on target_user.id=log.target_id";
        String pattern =
                "%"
                        + search.toLowerCase(Locale.ROOT)
                                .replace("!", "!!")
                                .replace("%", "!%")
                                .replace("_", "!_")
                        + "%";
        args.add(pattern);
        args.add(pattern);
        args.add(pattern);
        args.add(pattern);
        args.add(pattern);
        if (action != null && !action.isBlank()) {
            where += " and action=?";
            args.add(action);
        }
        if (actor != null) {
            where += " and actor_id=?";
            args.add(actor);
        }
        if (target != null) {
            where += " and target_id=?";
            args.add(target);
        }
        if (from != null) {
            where += " and occurred_at>=?";
            args.add(Timestamp.from(from));
        }
        if (to != null) {
            where += " and occurred_at<=?";
            args.add(Timestamp.from(to));
        }
        long total =
                jdbc.queryForObject(
                        "select count(*) from " + source + where, Long.class, args.toArray());
        args.add(size);
        args.add((long) page * size);
        var rows =
                jdbc.query(
                        "select log.*, actor_user.username actor_username, target_user.username target_username from "
                                + source
                                + where
                                + " order by occurred_at desc,log.id desc limit ? offset ?",
                        (rs, n) ->
                                new AdministrativeAuditView(
                                        rs.getLong("id"),
                                        rs.getLong("actor_id"),
                                        rs.getString("actor_name"),
                                        rs.getLong("target_id"),
                                        rs.getString("target_name"),
                                        rs.getString("action"),
                                        rs.getTimestamp("occurred_at").toInstant(),
                                        rs.getString("reason"),
                                        rs.getString("before_value"),
                                        rs.getString("after_value"),
                                        rs.getString("actor_username"),
                                        rs.getString("target_username")),
                        args.toArray());
        return new AdministrativeAuditPage(rows, page, size, total, (total + size - 1) / size);
    }
}
