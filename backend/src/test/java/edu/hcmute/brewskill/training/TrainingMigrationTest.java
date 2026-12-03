package edu.hcmute.brewskill.training;

import static org.assertj.core.api.Assertions.*;

import edu.hcmute.brewskill.identity.IdentityTestInitializer;
import java.util.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.*;

@SpringBootTest
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class TrainingMigrationTest {
    @Autowired JdbcTemplate jdbc;

    private Flyway version(String schema, Integer target) {
        var configuration =
                Flyway.configure()
                        .dataSource(jdbc.getDataSource())
                        .schemas(schema)
                        .defaultSchema(schema);
        if (target != null) configuration.target(target.toString());
        return configuration.load();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 8, 9})
    void freshAndExistingRuntimeUpgradesPreserveDataAndEveryAppliedChecksum(int previous) {
        String schema = "training_upgrade_" + previous;
        if (previous > 0) version(schema, previous).migrate();
        List<Map<String, Object>> history =
                previous == 0
                        ? List.of()
                        : jdbc.queryForList(
                                "SELECT version,checksum,success FROM "
                                        + schema
                                        + ".flyway_schema_history WHERE version IS NOT NULL ORDER BY installed_rank");
        if (previous > 0)
            jdbc.update(
                    "INSERT INTO "
                            + schema
                            + ".users(id,username,password_hash,full_name,status) VALUES (101,'training.legacy','test-only','Preserved legacy','ACTIVE')");
        version(schema, null).migrate();
        version(schema, null).validate();
        assertThat(
                        jdbc.queryForList(
                                "SELECT version,checksum,success FROM "
                                        + schema
                                        + ".flyway_schema_history WHERE version IS NOT NULL AND version::integer<=? ORDER BY installed_rank",
                                previous))
                .isEqualTo(history);
        assertThat(version(schema, null).info().pending()).isEmpty();
        assertThat(
                        jdbc.queryForObject(
                                "SELECT count(*) FROM "
                                        + schema
                                        + ".flyway_schema_history WHERE version IS NOT NULL",
                                Integer.class))
                .isEqualTo(10);
        if (previous > 0)
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT full_name FROM " + schema + ".users WHERE id=101",
                                    String.class))
                    .isEqualTo("Preserved legacy");
        for (String table :
                List.of(
                        "training_programs",
                        "training_program_skills",
                        "training_program_enrollments",
                        "training_assignment_notices"))
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT count(*) FROM " + schema + "." + table, Integer.class))
                    .isZero();
        assertThat(
                        jdbc.queryForObject(
                                "SELECT count(*) FROM information_schema.tables WHERE table_schema=? AND table_name LIKE '%training_task%'",
                                Integer.class, schema))
                .isZero();
    }
}
