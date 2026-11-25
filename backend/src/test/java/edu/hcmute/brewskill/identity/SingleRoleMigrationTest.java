package edu.hcmute.brewskill.identity;

import static org.assertj.core.api.Assertions.*;

import java.nio.file.*;
import java.sql.SQLException;
import java.util.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.*;

@SpringBootTest
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class SingleRoleMigrationTest {
    private static final Logger log = LoggerFactory.getLogger(SingleRoleMigrationTest.class);
    @Autowired JdbcTemplate jdbc;
    @Autowired Flyway applicationFlyway;

    private Flyway version(String schema, String target) {
        var config =
                Flyway.configure()
                        .dataSource(jdbc.getDataSource())
                        .schemas(schema)
                        .defaultSchema(schema);
        if (target != null) config.target(target);
        return config.load();
    }

    private void execute(String schema, String sql) throws Exception {
        try (var connection = Objects.requireNonNull(jdbc.getDataSource()).getConnection()) {
            String originalSchema = connection.getSchema();
            String originalSearchPath;
            try (var statement = connection.createStatement();
                    var result = statement.executeQuery("SHOW search_path")) {
                result.next();
                originalSearchPath = result.getString(1);
            }
            try {
                connection.setSchema(schema);
                try (var statement = connection.createStatement()) {
                    try {
                        statement.execute(sql);
                    } catch (Exception failure) {
                        statement.execute("ROLLBACK");
                        throw failure;
                    }
                }
            } finally {
                // Hikari has no configured schema to reset; restore before returning this
                // connection.
                connection.setSchema(originalSchema);
                try (var reset =
                        connection.prepareStatement("SELECT set_config('search_path', ?, false)")) {
                    reset.setString(1, originalSearchPath);
                    reset.execute();
                }
            }
        }
    }

    private void assertSearchPath(String expected) {
        assertThat(jdbc.queryForObject("SHOW search_path", String.class))
                .as("Pooled connection search_path after isolated SQL")
                .isEqualTo(expected);
    }

    private void resolve(String schema, String json) throws Exception {
        String sql =
                Files.readString(Path.of("../scripts/Resolve-LegacyRoles.sql"))
                        .replace(":'resolution_json'", "'" + json + "'")
                        .replace(
                                ":'authorization_reference'",
                                "'Explicit synthetic owner test authorization'");
        execute(schema, sql);
    }

    @Test
    void blockedUpgradeDoesNotChooseRolesAndExplicitRemediationPreservesLegacyIdentityAndAudit()
            throws Exception {
        String schema = "single_role_upgrade_test";
        String originalSearchPath = jdbc.queryForObject("SHOW search_path", String.class);
        String originalSchema = jdbc.queryForObject("SELECT current_schema", String.class);
        String historyQuery =
                "SELECT version,description,checksum,success FROM public.flyway_schema_history WHERE version IS NOT NULL ORDER BY installed_rank";
        var applicationHistory = jdbc.queryForList(historyQuery);
        try {
            version(schema, "4").migrate();
            StringBuilder fixture = new StringBuilder("BEGIN;");
            for (int id = 1; id <= 4; id++) {
                fixture.append(
                                "INSERT INTO users(id,username,email,password_hash,full_name,status,onboarding_status,authorization_version) VALUES (")
                        .append(id)
                        .append(",'legacy")
                        .append(id)
                        .append("','legacy")
                        .append(id)
                        .append("@example.test','synthetic-hash-")
                        .append(id)
                        .append("','Legacy','")
                        .append(id == 4 ? "LOCKED" : "ACTIVE")
                        .append("','COMPLETED',7);");
            }
            fixture.append(
                            "INSERT INTO user_roles VALUES (1,'ADMIN'),(2,'BARISTA'),(3,'BARISTA'),(3,'TRAINER'),(4,'BARISTA'),(4,'TRAINER');")
                    .append("INSERT INTO user_default_roles SELECT user_id,role FROM user_roles;")
                    .append(
                            "INSERT INTO manager_role_requests(user_id,status,created_at,reviewed_at,reviewer_id) VALUES (2,'APPROVED',now(),now(),1);")
                    .append(
                            "INSERT INTO identity_contexts VALUES (repeat('a',64),3,7,'ONBOARDING',now()+interval '5 minutes'),(repeat('b',64),4,7,'GOOGLE_HANDOFF',now()+interval '1 minute');COMMIT;");
            fixture.append("SELECT setval(pg_get_serial_sequence('users','id'),4,true);");
            execute(schema, fixture.toString());
            assertSearchPath(originalSearchPath);
            var identities =
                    jdbc.queryForList(
                            "SELECT id,username,email,password_hash,status FROM "
                                    + schema
                                    + ".users ORDER BY id");
            var audit = jdbc.queryForList("SELECT * FROM " + schema + ".manager_role_requests");
            version(schema, "5").migrate();
            assertThatThrownBy(() -> version(schema, null).migrate())
                    .hasStackTraceContaining(
                            "Explicit role remediation required for account IDs: 3,4")
                    .satisfies(
                            failure -> {
                                Throwable original = failure;
                                while (original.getCause() != null) original = original.getCause();
                                assertThat(original).isInstanceOf(SQLException.class);
                                SQLException sql = (SQLException) original;
                                log.info(
                                        "Expected V6 preflight rejection: SQLSTATE={}, original SQL exception={}",
                                        sql.getSQLState(),
                                        sql.getMessage());
                                assertThat(sql.getSQLState()).isEqualTo("23514");
                                assertThat(sql.getMessage())
                                        .contains(
                                                "Explicit role remediation required for account IDs: 3,4");
                            });
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT count(*) FROM "
                                            + schema
                                            + ".user_roles WHERE user_id=3",
                                    Integer.class))
                    .isEqualTo(2);
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT count(*) FROM "
                                            + schema
                                            + ".flyway_schema_history WHERE version='6'",
                                    Integer.class))
                    .isZero();
            assertThatThrownBy(
                            () ->
                                    resolve(
                                            schema,
                                            "[{\"userId\":3,\"expectedVersion\":7,\"role\":\"BARISTA\"},{\"userId\":4,\"expectedVersion\":99,\"role\":null}]"))
                    .hasMessageContaining("state/version changed");
            assertSearchPath(originalSearchPath);
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT count(*) FROM " + schema + ".role_policy_remediations",
                                    Integer.class))
                    .isZero();
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT count(*) FROM "
                                            + schema
                                            + ".user_roles WHERE user_id=3",
                                    Integer.class))
                    .isEqualTo(2);
            resolve(
                    schema,
                    "[{\"userId\":3,\"expectedVersion\":7,\"role\":\"BARISTA\"},{\"userId\":4,\"expectedVersion\":7,\"role\":null}]");
            assertSearchPath(originalSearchPath);
            version(schema, null).migrate();
            assertThat(version(schema, null).validateWithResult().validationSuccessful).isTrue();
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT count(*) FROM "
                                            + schema
                                            + ".users WHERE created_at IS NOT NULL",
                                    Integer.class))
                    .isZero();

            assertThat(
                            jdbc.queryForList(
                                    "SELECT id,username,email,password_hash,status FROM "
                                            + schema
                                            + ".users ORDER BY id"))
                    .isEqualTo(identities);
            assertThat(jdbc.queryForList("SELECT * FROM " + schema + ".manager_role_requests"))
                    .isEqualTo(audit);
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT count(*) FROM " + schema + ".identity_contexts",
                                    Integer.class))
                    .isZero();
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT count(*) FROM "
                                            + schema
                                            + ".role_policy_remediations WHERE previous_roles=ARRAY['BARISTA','TRAINER'] AND previous_version=7 AND resolved_version=8",
                                    Integer.class))
                    .isEqualTo(2);
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT authorization_version FROM "
                                            + schema
                                            + ".users WHERE id=3",
                                    Long.class))
                    .isEqualTo(8);
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT onboarding_status FROM " + schema + ".users WHERE id=4",
                                    String.class))
                    .isEqualTo("NOT_SELECTED");
            assertThatThrownBy(
                            () ->
                                    jdbc.update(
                                            "INSERT INTO "
                                                    + schema
                                                    + ".user_roles VALUES (2,'TRAINER')"))
                    .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
            assertThatThrownBy(
                            () ->
                                    jdbc.update(
                                            "UPDATE "
                                                    + schema
                                                    + ".users SET onboarding_status='COMPLETED' WHERE id=4"))
                    .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
            jdbc.update(
                    "INSERT INTO "
                            + schema
                            + ".users(username,email,password_hash,full_name,status) VALUES ('new.null',NULL,'synthetic','Optional email','ACTIVE')");
            jdbc.update(
                    "INSERT INTO "
                            + schema
                            + ".users(username,email,password_hash,full_name,status) VALUES ('other.null',NULL,'synthetic','Optional email','ACTIVE')");
        } finally {
            jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        }
        assertSearchPath(originalSearchPath);
        assertThat(jdbc.queryForObject("SELECT current_schema", String.class))
                .isEqualTo(originalSchema);
        assertThat(jdbc.queryForList(historyQuery)).isEqualTo(applicationHistory);
        assertThat(applicationFlyway.info().pending()).isEmpty();
        assertThat(applicationFlyway.validateWithResult().validationSuccessful).isTrue();
    }
}
