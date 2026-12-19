package com.proyecto.Backend.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;

class SecurityConfigTest {

    @Test
    void corsAllowsIonicOriginsAndAnExplicitLanDevelopmentOrigin() {
        SecurityConfig securityConfig = new SecurityConfig();
        ReflectionTestUtils.setField(
                securityConfig,
                "allowedOrigins",
                "https://localhost,capacitor://localhost,http://localhost,http://10.110.16.29:[*]");

        CorsConfiguration cors = securityConfig.corsConfigurationSource()
                .getCorsConfiguration(new MockHttpServletRequest());

        assertEquals("https://localhost", cors.checkOrigin("https://localhost"));
        assertEquals("capacitor://localhost", cors.checkOrigin("capacitor://localhost"));
        assertEquals("http://localhost", cors.checkOrigin("http://localhost"));
        assertEquals("http://10.110.16.29:8100", cors.checkOrigin("http://10.110.16.29:8100"));
        assertNull(cors.checkOrigin("http://10.110.16.30:8100"));
        assertTrue(cors.getAllowedHeaders().contains("Authorization"));
        assertTrue(cors.getAllowedMethods().contains("OPTIONS"));
    }
}
