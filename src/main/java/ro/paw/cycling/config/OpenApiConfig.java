package ro.paw.cycling.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configurație OpenAPI 3 / Swagger UI (/swagger-ui.html).
 * Permite testarea endpoint-urilor REST fie prin sesiunea web activă (/login),
 * fie prin butonul "Authorize" (HTTP Basic cu email și parolă).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cyclingPortalOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("VeloApp — Cycling Portal REST API")
                        .version("1.0.0")
                        .description("API REST cu DTO-uri imutabile pentru funcționalități, provocări de ciclism, ture și utilizatori."))
                .components(new Components()
                        .addSecuritySchemes("basicAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")
                                .description("Autentificare cu email/username și parolă (ex: marco.admin@veloapp.ro / admin1234)")))
                .addSecurityItem(new SecurityRequirement().addList("basicAuth"));
    }
}
