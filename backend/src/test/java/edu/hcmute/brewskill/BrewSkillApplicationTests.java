package edu.hcmute.brewskill;

import static org.assertj.core.api.Assertions.assertThat;

import edu.hcmute.brewskill.identity.IdentityTestInitializer;
import java.util.Arrays;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class BrewSkillApplicationTests {
    private static final Logger log = LoggerFactory.getLogger(BrewSkillApplicationTests.class);
    @Autowired private Flyway flyway;
    @Autowired private JdbcTemplate jdbc;

    @Test
    void contextStartsWithFlywayEnabled() {
        jdbc.execute(
                (ConnectionCallback<Void>)
                        connection -> {
                            try (var statement = connection.createStatement();
                                    var result = statement.executeQuery("SHOW search_path")) {
                                result.next();
                                log.info(
                                        "Test datasource: product={}, connection schema={}, search_path={}, Flyway default schema={}, configured schemas={}",
                                        connection.getMetaData().getDatabaseProductName(),
                                        connection.getSchema(),
                                        result.getString(1),
                                        flyway.getConfiguration().getDefaultSchema(),
                                        Arrays.toString(flyway.getConfiguration().getSchemas()));
                            }
                            return null;
                        });
        log.info(
                "Public Flyway history: {}",
                jdbc.queryForList(
                        "SELECT version,description,success FROM public.flyway_schema_history WHERE version IS NOT NULL ORDER BY installed_rank"));
        var info = flyway.info();
        for (var migration : info.all()) {
            log.info(
                    "Flyway migration: version={}, description={}, state={}",
                    migration.getVersion(),
                    migration.getDescription(),
                    migration.getState());
        }
        var pending = info.pending();
        var details =
                Arrays.stream(pending)
                        .map(
                                migration ->
                                        "version="
                                                + migration.getVersion()
                                                + ", description="
                                                + migration.getDescription()
                                                + ", state="
                                                + migration.getState())
                        .toList();
        assertThat(pending).as("Pending Flyway migrations: %s", details).isEmpty();
        assertThat(flyway.validateWithResult().validationSuccessful).isTrue();
    }
}
