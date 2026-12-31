package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

@ConfigurationProperties("report-service")
public record ReportProperties(String baseUrl, @DefaultValue("5s") Duration timeout) {
}