package com.example.resilient_api.infrastructure.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Reportes API",
                version = "v1",
                description = "API reactiva para registrar y consultar reportes de bootcamp.",
                contact = @Contact(name = "Pragma"),
                license = @License(name = "Proprietary")
        )
)
public class OpenApiConfig {
}