package edu.hcmute.brewskill.identity;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import edu.hcmute.brewskill.identity.config.*;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.entity.User;
import java.time.Duration;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.crypto.password.PasswordEncoder;

class DevelopmentAdminBootstrapTest {
    private final UserRepository users = mock(UserRepository.class);
    private final PasswordEncoder passwords = mock(PasswordEncoder.class);
    private static final String PASSWORD = "Test-provisioning-password!";

    private AuthenticationProperties properties(boolean enabled, String password) {
        return new AuthenticationProperties(
                "brewskill",
                "brewskill-api",
                Duration.ofMinutes(5),
                null,
                null,
                true,
                new AuthenticationProperties.Bootstrap(
                        enabled,
                        "bootstrap.admin",
                        "admin@example.test",
                        "Development Admin",
                        password));
    }

    private DevelopmentAdminBootstrap runner(
            AuthenticationProperties properties, String... profiles) {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles(profiles);
        return new DevelopmentAdminBootstrap(properties, environment, users, passwords);
    }

    @Test
    void disabledBootstrapDoesNotReadOrWriteUsers() {
        runner(properties(false, null), "prod").run(null);
        verifyNoInteractions(users, passwords);
    }

    @Test
    void enabledBootstrapRequiresExclusivelyDevAndNeverPrintsConfiguration() {
        for (String[] profiles : new String[][] {{}, {"prod"}, {"dev", "prod"}, {"test"}}) {
            assertThatIllegalStateException()
                    .isThrownBy(() -> runner(properties(true, PASSWORD), profiles).run(null));
        }
        assertThat(properties(true, PASSWORD).toString()).doesNotContain(PASSWORD);
        verifyNoInteractions(users, passwords);
    }

    @Test
    void missingWeakOrOversizedPasswordFailsBeforeAnyDatabaseChange() {
        for (String password : new String[] {null, "", "too short", "é".repeat(40)}) {
            assertThatIllegalStateException()
                    .isThrownBy(() -> runner(properties(true, password), "dev").run(null));
        }
        verify(users, never()).saveAndFlush(any());
        verifyNoInteractions(passwords);
    }

    @Test
    void invalidIdentityFailsSafelyBeforeDatabaseAccess() {
        var invalid =
                new AuthenticationProperties(
                        "brewskill",
                        "brewskill-api",
                        Duration.ofMinutes(5),
                        null,
                        null,
                        true,
                        new AuthenticationProperties.Bootstrap(
                                true, "", "invalid-email", "", PASSWORD));
        assertThatIllegalStateException()
                .isThrownBy(() -> runner(invalid, "dev").run(null))
                .withMessageNotContaining(PASSWORD);
        verifyNoInteractions(users, passwords);
    }

    @Test
    void createsOnlyEncodedActiveAdminAndSerializesInitialization() {
        when(passwords.encode(PASSWORD)).thenReturn("encoded-test-password");
        when(users.findByUsername("bootstrap.admin")).thenReturn(Optional.empty());
        runner(properties(true, PASSWORD), "dev").run(null);
        var capture = org.mockito.ArgumentCaptor.forClass(User.class);
        var order = inOrder(users, passwords);
        order.verify(users).acquireBootstrapLock();
        order.verify(users).findByUsername("bootstrap.admin");
        order.verify(passwords).encode(PASSWORD);
        order.verify(users).saveAndFlush(capture.capture());
        assertThat(capture.getValue().getRoles()).containsExactly(Role.ADMIN);
        assertThat(capture.getValue().getStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(capture.getValue().getPasswordHash()).isEqualTo("encoded-test-password");
    }

    @Test
    void existingMatchingAdminIsNeverOverwrittenOrRehashed() {
        User existing =
                User.passwordUser(
                        "bootstrap.admin",
                        "admin@example.test",
                        "Existing Name",
                        "existing-hash",
                        Set.of(Role.ADMIN));
        when(users.findByUsername("bootstrap.admin")).thenReturn(Optional.of(existing));
        runner(properties(true, PASSWORD), "dev").run(null);
        runner(properties(true, PASSWORD), "dev").run(null);
        verify(users, never()).saveAndFlush(any());
        verifyNoInteractions(passwords);
        assertThat(existing.getFullName()).isEqualTo("Existing Name");
        assertThat(existing.getPasswordHash()).isEqualTo("existing-hash");
    }

    @Test
    void refusesToPromoteOrUnlockAnExistingAccount() {
        for (Role role : new Role[] {Role.BARISTA, Role.ADMIN}) {
            User existing =
                    User.passwordUser(
                            "bootstrap.admin",
                            "admin@example.test",
                            "Existing",
                            "hash",
                            Set.of(role));
            if (role == Role.ADMIN) existing.changeStatus(AccountStatus.LOCKED);
            when(users.findByUsername("bootstrap.admin")).thenReturn(Optional.of(existing));
            assertThatIllegalStateException()
                    .isThrownBy(() -> runner(properties(true, PASSWORD), "dev").run(null));
        }
        verify(users, never()).saveAndFlush(any());
        verifyNoInteractions(passwords);
    }
}
