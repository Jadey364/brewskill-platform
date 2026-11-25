package edu.hcmute.brewskill.identity;

import static org.assertj.core.api.Assertions.*;

import edu.hcmute.brewskill.identity.domain.*;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RolePolicyTest {
    @Test
    void acceptsExactlyTheFourSingletonAssignedSets() {
        Role[] roles = Role.values();
        for (int mask = 0; mask < 16; mask++) {
            Set<Role> selected = new HashSet<>();
            for (int bit = 0; bit < 4; bit++)
                if ((mask & (1 << bit)) != 0) selected.add(roles[bit]);
            boolean allowed = selected.size() == 1;
            if (allowed) assertThat(RolePolicy.requireCompatible(selected)).isEqualTo(selected);
            else
                assertThatIllegalArgumentException()
                        .isThrownBy(() -> RolePolicy.requireCompatible(selected));
        }
    }

    @Test
    void activeRoleMustExactlyEqualTheSingleAssignedRole() {
        for (Role role : Role.values()) {
            Set<Role> assigned = Set.of(role);
            assertThat(RolePolicy.requireActive(assigned, assigned)).isEqualTo(assigned);
            for (Role other : Role.values())
                if (other != role)
                    assertThatIllegalArgumentException()
                            .isThrownBy(() -> RolePolicy.requireActive(assigned, Set.of(other)));
        }
        assertThatIllegalArgumentException()
                .isThrownBy(
                        () ->
                                RolePolicy.requireActive(
                                        Set.of(Role.BARISTA, Role.TRAINER), Set.of(Role.BARISTA)));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> RolePolicy.requireActive(Set.of(Role.BARISTA), Set.of()));
        assertThatIllegalArgumentException().isThrownBy(() -> RolePolicy.requireCompatible(null));
    }

    @Test
    void rejectsBlankAndBcryptTruncatedPasswordsWithoutTrimmingPasswords() {
        assertThat(PasswordPolicy.isSupported(" ")).isFalse();
        assertThat(PasswordPolicy.isSupported("é".repeat(37))).isFalse();
        assertThat(PasswordPolicy.isSupported("é".repeat(36))).isTrue();
        assertThat(PasswordPolicy.isSupported(" leading and trailing ")).isTrue();
    }
}
