package com.EduTrack.Classroom.StudentManagementSystem.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig
{
    @Bean
    public OpenAPI customOpenAPI()
    {
        // Define the "Bearer Auth" security scheme
        SecurityScheme bearerScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Paste your JWT token here (without 'Bearer ' prefix)");

        return new OpenAPI()
                .info(new Info()
                        .title("EduTrack - Classroom & Student Management System")
                        .version("1.0.0")
                        .description("REST API for managing students and batches in EduTrack. " +
                                "Supports full CRUD operations for both Batches and Students, " +
                                "with batch-based student filtering. " +
                                "Use /auth/register then /auth/login to get a JWT token, " +
                                "then click Authorize 🔒 to use protected endpoints.")
                        .contact(new Contact()
                                .name("EduTrack Team")
                                .email("support@edutrack.com")))
                // Register the scheme under the name "bearerAuth"
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", bearerScheme))
                // Apply it globally to all endpoints
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
