package edu.hcmute.brewskill.identity.domain;

import java.nio.charset.StandardCharsets;

public final class PasswordPolicy {
    private PasswordPolicy() {}

    public static boolean isRegistrationPassword(String password) {
        return isSupported(password)
                && password.codePointCount(0, password.length()) >= 8
                && password.codePoints().noneMatch(PasswordPolicy::isForbiddenWhitespace)
                && password.codePoints().noneMatch(cp -> cp >= 0xD800 && cp <= 0xDFFF);
    }

    /** Unicode White_Space plus the browser BOM whitespace, explicitly shared with JS. */
    private static boolean isForbiddenWhitespace(int cp) {
        return (cp >= 0x0009 && cp <= 0x000D)
                || cp == 0x0020
                || cp == 0x0085
                || cp == 0x00A0
                || cp == 0x1680
                || (cp >= 0x2000 && cp <= 0x200A)
                || cp == 0x2028
                || cp == 0x2029
                || cp == 0x202F
                || cp == 0x205F
                || cp == 0x3000
                || cp == 0xFEFF;
    }

    public static boolean isSupported(String password) {
        return password != null
                && !password.isBlank()
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
