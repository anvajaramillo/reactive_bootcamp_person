package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

@ConfigurationProperties("bootcamp-service")
public record BootcampProperties(String baseUrl, @DefaultValue("5s") Duration timeout) {
}