package edu.hcmute.brewskill.practice.config;

import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("brewskill.practice.media")
public record PracticeMediaProperties(Path directory) {
    public PracticeMediaProperties {
        if (directory == null)
            throw new IllegalArgumentException("A practice media storage directory is required.");
    }
}
