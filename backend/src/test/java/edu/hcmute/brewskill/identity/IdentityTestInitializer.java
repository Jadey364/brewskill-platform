package edu.hcmute.brewskill.identity;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPairGenerator;
import java.util.Base64;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

/** Fresh test-only keys are generated into ignored build output, never committed. */
public class IdentityTestInitializer
        implements ApplicationContextInitializer<ConfigurableApplicationContext> {
    private static final Path KEY_DIRECTORY = generateKeys();

    private static Path generateKeys() {
        try {
            Path directory =
                    Files.createTempDirectory(Path.of("target"), "identity-test-").toAbsolutePath();
            var generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            var pair = generator.generateKeyPair();
            Files.writeString(
                    directory.resolve("private.pem"),
                    pem("PRIVATE KEY", pair.getPrivate().getEncoded()));
            Files.writeString(
                    directory.resolve("public.pem"),
                    pem("PUBLIC KEY", pair.getPublic().getEncoded()));
            return directory;
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot provision test signing keys.", exception);
        }
    }

    private static String pem(String type, byte[] bytes) {
        return "-----BEGIN "
                + type
                + "-----\n"
                + Base64.getMimeEncoder(64, new byte[] {'\n'}).encodeToString(bytes)
                + "\n-----END "
                + type
                + "-----\n";
    }

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        TestPropertyValues.of(
                        "brewskill.auth.private-key="
                                + KEY_DIRECTORY.resolve("private.pem").toUri(),
                        "brewskill.auth.public-key=" + KEY_DIRECTORY.resolve("public.pem").toUri(),
                        "brewskill.auth.cookie-secure=false")
                .and("brewskill.account-security.otp-key=" + testOtpKey())
                .applyTo(context);
    }

    private static String testOtpKey() {
        byte[] bytes = new byte[32];
        new java.security.SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
}
