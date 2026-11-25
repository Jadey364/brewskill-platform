package edu.hcmute.brewskill.identity.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "brewskill.registration")
public record RegistrationProperties(int registerLimitPerMinute) {
    public RegistrationProperties {
        if (registerLimitPerMinute < 1 || registerLimitPerMinute > 1000)
            throw new IllegalArgumentException("Registration budget must be between 1 and 1000.");
    }
}
