package com.spicytechzz.backend.config;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

@Configuration
public class EnvironmentConfig {

    private final Environment environment;

    public EnvironmentConfig(Environment environment) {
        this.environment = environment;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void validateEnvironment() {
        EnvironmentValidator.validateRequiredProperty(environment, "spring.datasource.url");
        EnvironmentValidator.validateRequiredProperty(environment, "spring.datasource.username");
        EnvironmentValidator.validateRequiredProperty(environment, "spring.datasource.password");
        EnvironmentValidator.validateRequiredProperty(environment, "jwt.secret");
        EnvironmentValidator.validateRequiredProperty(environment, "mail.username");
        EnvironmentValidator.validateRequiredProperty(environment, "mail.password");
        EnvironmentValidator.validateJwtSecret(environment);
    }
}
