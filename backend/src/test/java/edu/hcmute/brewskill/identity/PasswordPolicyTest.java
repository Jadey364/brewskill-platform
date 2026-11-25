package edu.hcmute.brewskill.identity;

import static org.assertj.core.api.Assertions.*;

import edu.hcmute.brewskill.identity.domain.PasswordPolicy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PasswordPolicyTest {
    @ParameterizedTest
    @ValueSource(
            strings = {
                "abcdefgh",
                "12345678",
                "abc12345",
                "abc@1234",
                "abcdefghi",
                "咖啡师训练abcdefgh",
                "😀😀😀😀😀😀😀😀"
            })
    void acceptsApprovedPasswords(String value) {
        assertThat(PasswordPolicy.isRegistrationPassword(value)).isTrue();
    }

    @Test
    void rejectsEveryForbiddenWhitespaceAndLengthBoundary() {
        for (int cp :
                new int[] {
                    9, 10, 11, 12, 13, 32, 0x85, 0xA0, 0x1680, 0x2000, 0x2001, 0x2002, 0x2003,
                    0x2004, 0x2005, 0x2006, 0x2007, 0x2008, 0x2009, 0x200A, 0x2028, 0x2029, 0x202F,
                    0x205F, 0x3000, 0xFEFF
                }) {
            String whitespace = new String(Character.toChars(cp));
            for (String value :
                    new String[] {
                        whitespace + "abcdefgh",
                        "abcd" + whitespace + "efgh",
                        "abcdefgh" + whitespace
                    })
                assertThat(PasswordPolicy.isRegistrationPassword(value)).as("U+%04X", cp).isFalse();
        }
        assertThat(PasswordPolicy.isRegistrationPassword("abc1234")).isFalse();
        assertThat(PasswordPolicy.isRegistrationPassword("é".repeat(36))).isTrue();
        assertThat(PasswordPolicy.isRegistrationPassword("é".repeat(37))).isFalse();
        assertThat(PasswordPolicy.isRegistrationPassword("a".repeat(72))).isTrue();
        assertThat(PasswordPolicy.isRegistrationPassword("a".repeat(73))).isFalse();
        assertThat(PasswordPolicy.isRegistrationPassword("abcdefgh\uD800")).isFalse();
        assertThat(PasswordPolicy.isSupported(" old password ")).isTrue();
    }
}
