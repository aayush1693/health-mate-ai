package com.healthmate.config;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SecurityConfigTest {

    @Test
    void parsesCommaSeparatedOriginsTrimmingWhitespaceAndDroppingEmptyEntries() {
        List<String> origins = SecurityConfig.parseAllowedOrigins(
                " https://app.example.com , \n http://localhost:5173 ,,  ");

        assertThat(origins).containsExactly("https://app.example.com", "http://localhost:5173");
    }

    @Test
    void fallsBackToLocalDevelopmentOriginsWhenNoOriginsAreConfigured() {
        assertThat(SecurityConfig.parseAllowedOrigins("  , , "))
                .containsExactly("http://localhost:3000", "http://127.0.0.1:3000");
    }

    @Test
    void rejectsWildcardOriginBecauseCredentialsAreEnabled() {
        assertThatThrownBy(() -> SecurityConfig.parseAllowedOrigins("https://app.example.com, *"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("credentials");
    }
}
