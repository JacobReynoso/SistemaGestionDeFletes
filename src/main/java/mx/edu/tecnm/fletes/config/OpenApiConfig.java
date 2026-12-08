package mx.edu.tecnm.fletes.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

/**
 * Documentación OpenAPI disponible en /swagger-ui.html (RNF-03).
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API Sistema de Gestión de Fletes - UFLETSA",
                version = "v1",
                description = "Backend para cotización, operación, seguimiento y facturación de fletes"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
