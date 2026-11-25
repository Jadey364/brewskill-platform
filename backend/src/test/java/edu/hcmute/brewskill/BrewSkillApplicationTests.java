package edu.hcmute.brewskill;

import static org.assertj.core.api.Assertions.assertThat;

import edu.hcmute.brewskill.identity.IdentityTestInitializer;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class BrewSkillApplicationTests {
    @Autowired private Flyway flyway;

    @Test
    void contextStartsWithFlywayEnabled() {
        assertThat(flyway.info().pending()).isEmpty();
        assertThat(flyway.validateWithResult().validationSuccessful).isTrue();
    }
}
