package com.spicytechzz.backend.config;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CorsPropertiesTest {

    @Test
    void shouldUseDefaultOriginsWhenNotConfigured() {
        CorsProperties properties = new CorsProperties();

        assertThat(properties.getAllowedOrigins())
                .containsExactly(
                        "http://localhost:5173",
                        "http://127.0.0.1:5173",
                        "http://localhost:3000");
    }

    @Test
    void shouldKeepConfiguredOrigins() {
        CorsProperties properties = new CorsProperties();
        properties.setAllowedOrigins(List.of("https://app.example.com", "https://admin.example.com"));

        assertThat(properties.getAllowedOrigins())
                .containsExactly("https://app.example.com", "https://admin.example.com");
    }
}
