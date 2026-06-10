package com.ina.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class InaPaySwaggerConfigurationTest {

    @Test
    void testOpenAPI(){
        InaPaySwaggerConfiguration config = new InaPaySwaggerConfiguration();
        OpenAPI openAPI = config.openAPI();

        Info info = openAPI.getInfo();
        assertNotNull(info, "Info should not be null");
        assertEquals("InaPay TXN REST API", info.getTitle());
        assertEquals("InaPay TXN REST APIs.", info.getDescription());
        assertEquals("1.0", info.getVersion());

        List<SecurityRequirement> securityRequirements = openAPI.getSecurity();
        assertNotNull(securityRequirements);
        assertFalse(securityRequirements.isEmpty());
        assertTrue(securityRequirements.getFirst().containsKey("Bearer Authentication"));

        Map<String, SecurityScheme> schemes = openAPI.getComponents().getSecuritySchemes();
        assertNotNull(schemes);
        assertTrue(schemes.containsKey("Bearer Authentication"));

        SecurityScheme scheme = schemes.get("Bearer Authentication");
        assertEquals(SecurityScheme.Type.HTTP, scheme.getType());
        assertEquals("bearer", scheme.getScheme());
        assertEquals("JWT", scheme.getBearerFormat());
    }

}
