package com.healthmate.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI healthMateOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("HealthMate AI API")
                        .version("1.0.0")
                        .description("REST API for HealthMate AI authentication and user profile management.")
                        .contact(new Contact()
                                .name("HealthMate AI Team")
                                .url("https://github.com/aayush1693/health-mate-ai")
                                .email("support@healthmate.ai")))
                .components(new Components().addSecuritySchemes(BEARER_AUTH,
                        new SecurityScheme()
                                .name(BEARER_AUTH)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT from POST /api/auth/login, with or without the 'Bearer ' prefix.")));
    }
}
