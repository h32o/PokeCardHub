package com.basespringboot.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;


@Configuration
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
@OpenAPIDefinition(
        info = @Info(
                title = "PokeCardHub API",
                version = "0.0.1",
                description = "REST API for managing Pokemon TCG series, card sets and cards.",
                contact = @Contact(name = "PokeCardHub"),
                license = @License(name = "MIT")
        ),
        servers = {
                @Server(url = "http://localhost:8086", description = "Local dev server")
        }
)
public class OpenApiConfig {
}
