package com.basespringboot.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;


@Configuration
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
