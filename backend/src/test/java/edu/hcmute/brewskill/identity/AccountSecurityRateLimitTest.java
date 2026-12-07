package edu.hcmute.brewskill.identity;

import static org.assertj.core.api.Assertions.*;

import edu.hcmute.brewskill.identity.security.RegistrationRateLimiter;
import edu.hcmute.brewskill.identity.service.RateLimitFailure;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.*;

@SpringBootTest(
        properties = {
            "brewskill.account-security.login-peer-limit=2",
            "brewskill.account-security.login-identifier-limit=2",
            "brewskill.account-security.email-peer-limit=2",
            "brewskill.account-security.email-recipient-limit=2",
            "brewskill.account-security.verify-peer-limit=2"
        })
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class AccountSecurityRateLimitTest {
    @Autowired RegistrationRateLimiter limits;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void clean() {
        jdbc.update("DELETE FROM auth_request_limits");
    }

    @Test
    void loginLimitsBothDirectPeerAndCanonicalIdentifierAndPersistsRejections() {
        limits.login("peer-1", "User.Name");
        limits.login("peer-2", " user.name ");
        assertThatThrownBy(() -> limits.login("peer-3", "USER.NAME"))
                .isInstanceOf(RateLimitFailure.class);
        assertThat(
                        jdbc.queryForObject(
                                "SELECT max(request_count) FROM auth_request_limits",
                                Integer.class))
                .isEqualTo(3);
        jdbc.update("DELETE FROM auth_request_limits");
        limits.login("peer-1", "first");
        limits.login("peer-1", "second");
        assertThatThrownBy(() -> limits.login("peer-1", "third"))
                .isInstanceOf(RateLimitFailure.class);
        assertThat(jdbc.queryForList("SELECT bucket_key FROM auth_request_limits", String.class))
                .allMatch(value -> value.matches("[a-f0-9]{64}"));
    }

    @Test
    void emailRequestAndVerificationBudgetsSurviveFailuresAndResetAtExpiry() {
        limits.email("peer-1", "unknown@example.test");
        limits.email("peer-2", "unknown@example.test");
        assertThatThrownBy(() -> limits.email("peer-3", "unknown@example.test"))
                .isInstanceOf(RateLimitFailure.class);
        limits.verification("peer-1");
        limits.verification("peer-1");
        assertThatThrownBy(() -> limits.verification("peer-1"))
                .isInstanceOf(RateLimitFailure.class);
        jdbc.update("UPDATE auth_request_limits SET expires_at=now()-interval '1 second'");
        assertThatCode(() -> limits.verification("peer-1")).doesNotThrowAnyException();
    }
}
