package com.spicytechzz.backend.config;

import org.springframework.core.env.Environment;

public final class EnvironmentValidator {

    private EnvironmentValidator() {
    }

    public static void validateRequiredProperty(Environment environment, String propertyName) {
        String value = environment.getProperty(propertyName);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Required environment property '" + propertyName + "' is not set.");
        }
    }

    public static void validateJwtSecret(Environment environment) {
        String jwtSecret = environment.getProperty("jwt.secret");
        if (jwtSecret == null || jwtSecret.isBlank()) {
            throw new IllegalStateException("Required environment property 'jwt.secret' is not set.");
        }

        String normalizedSecret = jwtSecret.toLowerCase();
        boolean isPlaceholder = normalizedSecret.contains("change")
                || normalizedSecret.contains("cambia")
                || normalizedSecret.contains("example")
                || normalizedSecret.contains("your-")
                || normalizedSecret.contains("replace-me");

        if (isPlaceholder || jwtSecret.length() < 32) {
            throw new IllegalStateException("JWT secret is too weak or still uses a placeholder value.");
        }
    }
}
