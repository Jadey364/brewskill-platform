package edu.hcmute.brewskill.identity.config;

import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("brewskill.avatar")
public record AvatarProperties(Path directory) {
    public AvatarProperties {
        if (directory == null)
            throw new IllegalArgumentException("An avatar storage directory is required.");
    }
}
