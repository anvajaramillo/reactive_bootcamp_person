package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.config;

import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ReportResilienceConfig {

    public static final String REPORT_INSTANCE = "report";

    @Bean
    public Retry reportRetry(RetryRegistry retryRegistry) {
        return retryRegistry.retry(REPORT_INSTANCE);
    }
}