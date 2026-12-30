package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp.config;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BootcampResilienceConfig {

    public static final String BOOTCAMP_INSTANCE = "bootcamp";

    @Bean
    public CircuitBreaker bootcampCircuitBreaker(CircuitBreakerRegistry circuitBreakerRegistry) {
        return circuitBreakerRegistry.circuitBreaker(BOOTCAMP_INSTANCE);
    }

    @Bean
    public Bulkhead bootcampBulkhead(BulkheadRegistry bulkheadRegistry) {
        return bulkheadRegistry.bulkhead(BOOTCAMP_INSTANCE);
    }

    @Bean
    public Retry bootcampRetry(RetryRegistry retryRegistry) {
        return retryRegistry.retry(BOOTCAMP_INSTANCE);
    }
}