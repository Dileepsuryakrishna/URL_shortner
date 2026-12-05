package com.linkvault.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "LinkVault - URL Shortener API",
                description = "Create short links and redirect visitors to their original URLs. "
                        + "The API documents the behavior currently implemented by the application.",
                version = "1.0.0"
        ),
        servers = @Server(
                url = "/",
                description = "Current application origin; uses the same host and port as this API."
        ),
        tags = {
                @Tag(name = "URL Shortening", description = "Create shortened URLs."),
                @Tag(name = "URL Redirection", description = "Resolve a short code and redirect to its destination.")
        }
)
public class OpenApiConfig {
}
