package com.ecommerce.loyalty.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Smart Loyalty Point Redemption API")
                        .version("1.0.0")
                        .description("API specification for the Smart Loyalty Point Redemption feature")
                        .contact(new Contact()
                                .name("E-Commerce Platform Team")
                                .email("ecommerce-api@example.com")))
                .servers(List.of(
                        new Server().url("http://localhost:8080/v1").description("Local server"),
                        new Server().url("https://api-dev.ecommerce.example.com/v1").description("Development server"),
                        new Server().url("https://api-staging.ecommerce.example.com/v1").description("Staging server"),
                        new Server().url("https://api.ecommerce.example.com/v1").description("Production server")
                ))
                .components(new Components()
                        .addSecuritySchemes("BearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT token obtained from authentication endpoint")));
    }
}