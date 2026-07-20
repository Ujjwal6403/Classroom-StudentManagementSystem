package com.EduTrack.Classroom.StudentManagementSystem.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig
{
    @Bean
    public OpenAPI customOpenAPI()
    {
        return new OpenAPI()
                .info(new Info()
                        .title("EduTrack - Classroom & Student Management System")
                        .version("1.0.0")
                        .description("REST API for managing students and batches in EduTrack. " +
                                "Supports full CRUD operations for both Batches and Students, " +
                                "with batch-based student filtering.")
                        .contact(new Contact()
                                .name("EduTrack Team")
                                .email("support@edutrack.com")));
    }
}
