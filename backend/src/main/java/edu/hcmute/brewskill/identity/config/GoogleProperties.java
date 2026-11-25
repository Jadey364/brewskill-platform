package edu.hcmute.brewskill.identity.config;

import java.net.URI;
import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "brewskill.google")
public record GoogleProperties(
        boolean enabled, String clientId, String clientSecret, URI publicUrl) {
    public GoogleProperties {
        if (publicUrl == null
                || publicUrl.getHost() == null
                || publicUrl.getUserInfo() != null
                || publicUrl.getQuery() != null
                || publicUrl.getFragment() != null
                || !(publicUrl.getPath().isEmpty() || publicUrl.getPath().equals("/"))
                || !("https".equals(publicUrl.getScheme())
                        || ("http".equals(publicUrl.getScheme())
                                && Set.of("localhost", "127.0.0.1", "[::1]")
                                        .contains(publicUrl.getHost()))))
            throw new IllegalArgumentException(
                    "A trusted HTTPS public origin or loopback HTTP origin is required.");
        if (enabled
                && (clientId == null
                        || clientId.isBlank()
                        || clientSecret == null
                        || clientSecret.isBlank()))
            throw new IllegalArgumentException(
                    "Enabled Google sign-in requires external client credentials.");
    }

    public String origin() {
        return publicUrl.toString().replaceAll("/$", "");
    }

    @Override
    public String toString() {
        return "GoogleProperties[redacted]";
    }
}
