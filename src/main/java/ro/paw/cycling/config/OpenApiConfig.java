package ro.paw.cycling.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuratie OpenAPI / Swagger UI (conform Laboratorului 4, Partea 5.4).
 * Adauga butonul "Authorize" in Swagger UI pentru autentificarea cu token JWT (Bearer).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cyclingPortalOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Cycling Mobile App - Presentation & Community Portal API")
                        .version("1.0.0")
                        .description("API REST securizat cu JWT (USER / ADMIN) pentru aplicatia mobila de ciclism."))
                .components(new Components()
                        .addSecuritySchemes("bearer", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Lipiti aici token-ul JWT (accessToken) obtinut la POST /api/auth/login")))
                .addSecurityItem(new SecurityRequirement().addList("bearer"));
    }
}
