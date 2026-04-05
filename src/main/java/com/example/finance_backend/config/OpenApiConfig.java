package com.example.finance_backend.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title       = "Finance Dashboard API",
                version     = "1.0.0",
                description = "Finance Data Processing and Access Control Backend — Zorvyn Fintech Assessment",
                contact     = @Contact(name = "Manoj K", email = "manojk203017@gmail.com")
        ),
        servers = @Server(url = "http://localhost:8080", description = "Local development server")
)
@SecurityScheme(
        name        = "bearerAuth",
        type        = SecuritySchemeType.HTTP,
        scheme      = "bearer",
        bearerFormat = "JWT",
        description  = "Paste your JWT token here. Get it from POST /api/auth/login"
)
public class OpenApiConfig {
}
