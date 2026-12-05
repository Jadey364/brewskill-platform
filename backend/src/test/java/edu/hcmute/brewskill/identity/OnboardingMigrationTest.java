package edu.hcmute.brewskill.identity;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.*;

@SpringBootTest
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class OnboardingMigrationTest {
    @Autowired JdbcTemplate jdbc;

    @Test
    void upgradesV3PreservingIdentityHashesStatusRolesAndVersionsAndRemovesOnlyVerification() {
        String schema = "onboarding_v3_upgrade";
        var before =
                org.flywaydb.core.Flyway.configure()
                        .dataSource(jdbc.getDataSource())
                        .schemas(schema)
                        .defaultSchema(schema)
                        .target("3")
                        .load();
        try {
            before.migrate();
            for (int id = 1; id <= 5; id++) {
                jdbc.update(
                        "INSERT INTO "
                                + schema
                                + ".users(id,username,email,password_hash,full_name,status,authorization_version,email_verification_status) VALUES (?,?,?,?,?,?,?,?)",
                        id,
                        "legacy.user" + id,
                        "legacy" + id + "@example.test",
                        "preserved-hash-" + id,
                        "Legacy " + id,
                        id == 3 ? "LOCKED" : id == 4 ? "INACTIVE" : "ACTIVE",
                        id + 10,
                        id == 2 ? "PENDING" : "TRUSTED");
                if (id < 5)
                    jdbc.update(
                            "INSERT INTO " + schema + ".user_roles(user_id,role) VALUES (?,?)",
                            id,
                            id == 1
                                    ? "ADMIN"
                                    : id == 3 ? "TRAINER" : id == 4 ? "MANAGER" : "BARISTA");
            }
            var identities =
                    jdbc.queryForList(
                            "SELECT id,username,email,password_hash,status,authorization_version FROM "
                                    + schema
                                    + ".users ORDER BY id");
            var assigned =
                    jdbc.queryForList(
                            "SELECT user_id,role FROM "
                                    + schema
                                    + ".user_roles ORDER BY user_id,role");
            var history =
                    jdbc.queryForList(
                            "SELECT version,checksum FROM "
                                    + schema
                                    + ".flyway_schema_history WHERE version IS NOT NULL ORDER BY installed_rank");
            var upgrade =
                    org.flywaydb.core.Flyway.configure()
                            .dataSource(jdbc.getDataSource())
                            .schemas(schema)
                            .defaultSchema(schema)
                            .target("7")
                            .load();
            upgrade.migrate();
            assertThat(upgrade.validateWithResult().validationSuccessful).isTrue();
            assertThat(
                            jdbc.queryForList(
                                    "SELECT id,username,email,password_hash,status,authorization_version FROM "
                                            + schema
                                            + ".users ORDER BY id"))
                    .isEqualTo(identities);
            assertThat(
                            jdbc.queryForList(
                                    "SELECT user_id,role FROM "
                                            + schema
                                            + ".user_roles ORDER BY user_id,role"))
                    .isEqualTo(assigned);
            assertThat(
                            jdbc.queryForList(
                                    "SELECT user_id,role FROM "
                                            + schema
                                            + ".user_default_roles ORDER BY user_id,role"))
                    .isEqualTo(assigned);
            assertThat(
                            jdbc.queryForList(
                                    "SELECT version,checksum FROM "
                                            + schema
                                            + ".flyway_schema_history WHERE version IN ('1','2','3') ORDER BY installed_rank"))
                    .isEqualTo(history);
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT onboarding_status FROM " + schema + ".users WHERE id=2",
                                    String.class))
                    .isEqualTo("COMPLETED");
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT onboarding_status FROM " + schema + ".users WHERE id=5",
                                    String.class))
                    .isEqualTo("NOT_SELECTED");
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT count(*) FROM information_schema.columns WHERE table_schema=? AND column_name IN ('email_verification_status','email_verified_at')",
                                    Integer.class,
                                    schema))
                    .isZero();
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT to_regclass(?) IS NULL",
                                    Boolean.class,
                                    schema + ".email_verification_tokens"))
                    .isTrue();
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT to_regclass(?) IS NOT NULL",
                                    Boolean.class,
                                    schema + ".auth_request_limits"))
                    .isTrue();
            assertThatThrownBy(
                            () ->
                                    jdbc.update(
                                            "INSERT INTO "
                                                    + schema
                                                    + ".user_roles VALUES (1,'TRAINER')"))
                    .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
            assertThatThrownBy(
                            () ->
                                    jdbc.update(
                                            "DELETE FROM "
                                                    + schema
                                                    + ".user_default_roles WHERE user_id=2"))
                    .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        } finally {
            jdbc.execute("DROP SCHEMA " + schema + " CASCADE");
        }
    }
}
