package edu.hcmute.brewskill.identity.security;

import static org.assertj.core.api.Assertions.*;

import edu.hcmute.brewskill.identity.config.AuthenticationProperties;
import java.nio.file.*;
import java.security.KeyPairGenerator;
import java.time.Duration;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.DefaultResourceLoader;

class JwtConfigurationTest {
    @TempDir Path directory;

    @Test
    void missingExternalKeysAndUnboundedTtlFailClosed() {
        var config = new JwtConfiguration();
        for (Duration ttl :
                new Duration[] {Duration.ZERO, Duration.ofDays(1), Duration.ofMinutes(5)}) {
            var properties =
                    new AuthenticationProperties(
                            "brewskill", "brewskill-api", ttl, "", "", true, null);
            assertThatIllegalStateException()
                    .isThrownBy(() -> config.signingKey(properties, new DefaultResourceLoader()));
        }
    }

    @Test
    void mismatchedPrivateAndPublicKeysFailWithoutDisclosingKeyMaterial() throws Exception {
        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        String privatePem =
                pem("PRIVATE KEY", generator.generateKeyPair().getPrivate().getEncoded());
        Files.writeString(directory.resolve("private.pem"), privatePem);
        Files.writeString(
                directory.resolve("public.pem"),
                pem("PUBLIC KEY", generator.generateKeyPair().getPublic().getEncoded()));
        var properties =
                new AuthenticationProperties(
                        "brewskill",
                        "brewskill-api",
                        Duration.ofMinutes(5),
                        directory.resolve("private.pem").toUri().toString(),
                        directory.resolve("public.pem").toUri().toString(),
                        true,
                        null);
        assertThatIllegalStateException()
                .isThrownBy(
                        () ->
                                new JwtConfiguration()
                                        .signingKey(properties, new DefaultResourceLoader()))
                .withMessageNotContaining(privatePem)
                .withMessageContaining("matching RSA");
    }

    private String pem(String type, byte[] bytes) {
        return "-----BEGIN "
                + type
                + "-----\n"
                + Base64.getMimeEncoder(64, new byte[] {'\n'}).encodeToString(bytes)
                + "\n-----END "
                + type
                + "-----\n";
    }
}
