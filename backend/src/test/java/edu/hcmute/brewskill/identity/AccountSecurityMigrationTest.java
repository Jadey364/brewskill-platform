package edu.hcmute.brewskill.identity;

import static org.assertj.core.api.Assertions.*;

import java.util.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.*;

@SpringBootTest
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class AccountSecurityMigrationTest {
    @Autowired JdbcTemplate jdbc;

    @Test
    void upgradesV11WithoutTrustingLegacyEmailsOrChangingAccountDataAndHistory() {
        String schema = "account_security_upgrade";
        Flyway before =
                Flyway.configure()
                        .dataSource(jdbc.getDataSource())
                        .schemas(schema)
                        .defaultSchema(schema)
                        .target("11")
                        .load();
        try {
            before.migrate();
            jdbc.update(
                    "INSERT INTO "
                            + schema
                            + ".users(username,email,password_hash,full_name,status,authorization_version) VALUES ('legacy.local','local@example.test','retained-hash','Legacy Local','LOCKED',9)");
            jdbc.update(
                    "INSERT INTO "
                            + schema
                            + ".users(email,google_subject,full_name,status,authorization_version) VALUES ('google@example.test','retained-google-subject','Legacy Google','ACTIVE',7)");
            var original =
                    jdbc.queryForList(
                            "SELECT id,username,email,password_hash,google_subject,full_name,status,authorization_version,created_at FROM "
                                    + schema
                                    + ".users ORDER BY id");
            var history =
                    jdbc.queryForList(
                            "SELECT version,checksum,success FROM "
                                    + schema
                                    + ".flyway_schema_history ORDER BY installed_rank");
            Flyway after =
                    Flyway.configure()
                            .dataSource(jdbc.getDataSource())
                            .schemas(schema)
                            .defaultSchema(schema)
                            .target("12")
                            .load();
            after.migrate();
            after.validate();
            assertThat(
                            jdbc.queryForList(
                                    "SELECT id,username,email,password_hash,google_subject,full_name,status,authorization_version,created_at FROM "
                                            + schema
                                            + ".users ORDER BY id"))
                    .isEqualTo(original);
            assertThat(
                            jdbc.queryForList(
                                    "SELECT version,checksum,success FROM "
                                            + schema
                                            + ".flyway_schema_history WHERE version IS NULL OR version::integer<12 ORDER BY installed_rank"))
                    .isEqualTo(history);
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT count(*) FROM "
                                            + schema
                                            + ".users WHERE email_verified_at IS NULL AND legacy_email_login=true",
                                    Integer.class))
                    .isEqualTo(2);
            jdbc.update(
                    "INSERT INTO "
                            + schema
                            + ".users(username,email,password_hash,full_name,status) VALUES ('new.local','new@example.test','new-hash','New User','ACTIVE')");
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT legacy_email_login FROM "
                                            + schema
                                            + ".users WHERE username='new.local'",
                                    Boolean.class))
                    .isFalse();
            assertThat(after.info().pending()).isEmpty();
        } finally {
            jdbc.execute("DROP SCHEMA " + schema + " CASCADE");
        }
    }
}
