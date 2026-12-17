package edu.hcmute.brewskill.training;

import static org.assertj.core.api.Assertions.*;

import edu.hcmute.brewskill.identity.IdentityTestInitializer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.exception.FlywayValidateException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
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
    @ValueSource(ints = {0, 8, 9, 10, 12, 13, 14, 15, 17, 18})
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
                .isEqualTo(19);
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
                        "training_assignment_notices",
                        "learning_resources",
                        "learning_quiz_attempts",
                        "learning_practical_media"))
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

    @Test
    void v11FirstHistoryRejectsMissingTrainingMigrationWithoutOutOfOrder(@TempDir Path directory)
            throws Exception {
        for (var resource :
                new PathMatchingResourcePatternResolver()
                        .getResources("classpath:db/migration/V*.sql")) {
            String name = Objects.requireNonNull(resource.getFilename());
            if (!name.startsWith("V10__")
                    && Integer.parseInt(name.substring(1, name.indexOf("__"))) <= 11) {
                try (var input = resource.getInputStream()) {
                    Files.copy(input, directory.resolve(name));
                }
            }
        }
        String schema = "training_v11_first";
        Flyway.configure()
                .dataSource(jdbc.getDataSource())
                .schemas(schema)
                .defaultSchema(schema)
                .locations("filesystem:" + directory.toString().replace('\\', '/'))
                .load()
                .migrate();
        var history =
                jdbc.queryForList(
                        "SELECT version,checksum,success FROM "
                                + schema
                                + ".flyway_schema_history WHERE version IS NOT NULL ORDER BY installed_rank");
        assertThat(history).hasSize(10);
        assertThat(history.stream().map(row -> row.get("version")))
                .contains("11")
                .doesNotContain("10");
        assertThatThrownBy(() -> version(schema, null).migrate())
                .isInstanceOf(FlywayValidateException.class)
                .hasMessageContaining("Detected resolved migration not applied to database: 10");
        assertThat(
                        jdbc.queryForList(
                                "SELECT version,checksum,success FROM "
                                        + schema
                                        + ".flyway_schema_history WHERE version IS NOT NULL ORDER BY installed_rank"))
                .isEqualTo(history);
        assertThat(
                        jdbc.queryForObject(
                                "SELECT count(*) FROM information_schema.tables WHERE table_schema=? AND table_name='training_programs'",
                                Integer.class,
                                schema))
                .isZero();
    }

    @Test
    void v14RetainsEverySeededTrainingEvidenceAssessmentAndNoticeField() {
        String schema = "training_enhancement_retained";
        version(schema, 13).migrate();
        jdbc.update(
                "INSERT INTO "
                        + schema
                        + ".users(id,username,password_hash,full_name,status) VALUES (201,'retained.trainer','test-only','Retained Trainer','ACTIVE'),(202,'retained.barista','test-only','Retained Barista','ACTIVE')");
        jdbc.update(
                "INSERT INTO "
                        + schema
                        + ".competency_groups(id,name) VALUES (301,'Retained Group')");
        jdbc.update(
                "INSERT INTO "
                        + schema
                        + ".competency_skills(id,group_id,name,scoring_scale) VALUES (401,301,'Retained Skill','ONE_TO_FIVE')");
        jdbc.update(
                "INSERT INTO "
                        + schema
                        + ".competency_criteria(id,skill_id,name,position) VALUES (501,401,'Retained Criterion',0)");
        jdbc.update(
                "INSERT INTO "
                        + schema
                        + ".training_programs(id,name,target_date,created_by_id,assigned_trainer_id,version,created_at,updated_at,downstream_referenced) VALUES (601,'Retained Program','2026-12-20',201,201,7,now(),now(),true)");
        jdbc.update(
                "INSERT INTO "
                        + schema
                        + ".training_program_skills(id,program_id,skill_id,linked_at,downstream_referenced) VALUES (701,601,401,now(),true)");
        jdbc.update(
                "INSERT INTO "
                        + schema
                        + ".training_program_enrollments(id,program_id,barista_id,assigned_by_id,assigned_at,activation_version,downstream_referenced) VALUES (801,601,202,201,now(),2,true)");
        jdbc.update(
                "INSERT INTO "
                        + schema
                        + ".training_assignment_notices(id,enrollment_id,activation_version,recipient_id,created_at) VALUES (901,801,2,202,now())");
        jdbc.update(
                "INSERT INTO "
                        + schema
                        + ".practice_evidence(id,barista_id,skill_id,file_url,status) VALUES (1001,202,401,'https://example.org/retained','ASSESSED')");
        jdbc.update(
                "INSERT INTO "
                        + schema
                        + ".assessments(id,evidence_id,barista_id,trainer_id,total_score,feedback) VALUES (1101,1001,202,201,75,'Retained feedback')");
        jdbc.update(
                "INSERT INTO "
                        + schema
                        + ".criterion_scores(id,assessment_id,criterion_id,score_value) VALUES (1201,1101,501,3)");
        var snapshots = new LinkedHashMap<String, List<Map<String, Object>>>();
        var queries = new LinkedHashMap<String, String>();
        for (String table :
                List.of(
                        "users",
                        "competency_groups",
                        "competency_skills",
                        "competency_criteria",
                        "training_programs",
                        "training_program_skills",
                        "training_program_enrollments",
                        "training_assignment_notices",
                        "practice_evidence",
                        "assessments",
                        "criterion_scores")) {
            var rows = jdbc.queryForList("SELECT * FROM " + schema + "." + table + " ORDER BY id");
            snapshots.put(table, rows);
            queries.put(
                    table,
                    "SELECT "
                            + String.join(",", rows.get(0).keySet())
                            + " FROM "
                            + schema
                            + "."
                            + table
                            + " ORDER BY id");
        }
        var history =
                jdbc.queryForList(
                        "SELECT version,checksum,success FROM "
                                + schema
                                + ".flyway_schema_history ORDER BY installed_rank");
        version(schema, null).migrate();
        version(schema, null).validate();
        snapshots.forEach(
                (table, rows) ->
                        assertThat(jdbc.queryForList(queries.get(table)))
                                .as(table)
                                .isEqualTo(rows));
        assertThat(
                        jdbc.queryForList(
                                "SELECT version,checksum,success FROM "
                                        + schema
                                        + ".flyway_schema_history WHERE version IS NULL OR version::integer<=13 ORDER BY installed_rank"))
                .isEqualTo(history);
        assertThat(
                        jdbc.queryForObject(
                                "SELECT program_id FROM "
                                        + schema
                                        + ".practice_evidence WHERE id=1001",
                                Long.class))
                .isNull();
        assertThat(
                        jdbc.queryForObject(
                                "SELECT program_id FROM " + schema + ".assessments WHERE id=1101",
                                Long.class))
                .isNull();
        assertThat(
                        jdbc.queryForObject(
                                "SELECT event_type FROM "
                                        + schema
                                        + ".training_assignment_notices WHERE id=901",
                                String.class))
                .isEqualTo("ASSIGNED");
    }

    @Test
    void existingV14PracticeMediaDraftSurvivesV15WithoutInferredParticipation() {
        String schema = "training_media14_upgrade";
        version(schema, 14).migrate();
        jdbc.update(
                "INSERT INTO "
                        + schema
                        + ".users(id,username,password_hash,full_name,status) VALUES(501,'media.legacy','test','Legacy owner','ACTIVE')");
        jdbc.update(
                "INSERT INTO " + schema + ".competency_groups(id,name) VALUES(502,'Media group')");
        jdbc.update(
                "INSERT INTO "
                        + schema
                        + ".competency_skills(id,group_id,name,scoring_scale) VALUES(503,502,'Media skill','ONE_TO_FIVE')");
        jdbc.update(
                "INSERT INTO "
                        + schema
                        + ".practice_evidence(barista_id,skill_id,file_url,status,submission_date,media_key,media_type,media_size,original_filename,updated_date) VALUES(501,503,NULL,'DRAFT',NULL,'a.jpg','image/jpeg',64,'a.jpg',now())");
        var before =
                jdbc.queryForList(
                        "SELECT media_key,media_type,media_size,original_filename,updated_date,submission_date,status FROM "
                                + schema
                                + ".practice_evidence");
        var history =
                jdbc.queryForList(
                        "SELECT version,checksum FROM "
                                + schema
                                + ".flyway_schema_history WHERE version IS NOT NULL ORDER BY installed_rank");
        version(schema, null).migrate();
        version(schema, null).validate();
        assertThat(
                        jdbc.queryForList(
                                "SELECT media_key,media_type,media_size,original_filename,updated_date,submission_date,status FROM "
                                        + schema
                                        + ".practice_evidence"))
                .isEqualTo(before);
        assertThat(
                        jdbc.queryForList(
                                "SELECT version,checksum FROM "
                                        + schema
                                        + ".flyway_schema_history WHERE version::integer<=14 ORDER BY installed_rank"))
                .isEqualTo(history);
        assertThat(
                        jdbc.queryForObject(
                                "SELECT count(*) FROM "
                                        + schema
                                        + ".practice_evidence WHERE program_id IS NULL AND enrollment_id IS NULL AND program_skill_id IS NULL AND enrollment_activation_version IS NULL",
                                Integer.class))
                .isEqualTo(1);
    }
}
