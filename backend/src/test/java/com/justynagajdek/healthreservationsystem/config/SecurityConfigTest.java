package com.justynagajdek.healthreservationsystem.config;

import com.justynagajdek.healthreservationsystem.jwt.JwtAuthenticationFilter;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class SecurityConfigTest {

    @Test
    void allowsCancellationFromOnlyTheConfiguredFrontend() {
        String origin = "https://frontend.example.org";
        SecurityConfig security = new SecurityConfig(mock(JwtAuthenticationFilter.class));
        CorsConfiguration cors = security.corsConfigurationSource(origin)
                .getCorsConfiguration(new MockHttpServletRequest("OPTIONS", "/appointments/1/cancel-request"));

        assertThat(cors).isNotNull();
        assertThat(cors.checkOrigin(origin)).isEqualTo(origin);
        assertThat(cors.checkOrigin(origin + ".example.net")).isNull();
        assertThat(cors.checkOrigin("http://localhost:3000")).isNull();
        assertThat(cors.getAllowedMethods()).contains("PATCH");
        assertThat(cors.getAllowedHeaders()).contains("Authorization", "Content-Type");
    }
}
