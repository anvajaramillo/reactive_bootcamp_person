package com.reactive.bootcamp.person.infrastructure.entrypoints.rest.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Person API",
        version = "1.0.0",
        description = "Manages the persons and their enrollment in bootcamps"))
public class OpenApiConfig {
}