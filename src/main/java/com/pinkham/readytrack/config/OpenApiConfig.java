package com.pinkham.readytrack.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Registers a Bearer/JWT security scheme with springdoc so Swagger UI
 * renders an "Authorize" button. Without this, the API works fine but
 * Swagger UI has no way of knowing it should attach an Authorization
 * header to requests.
 */
@Configuration
@OpenAPIDefinition
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
}
