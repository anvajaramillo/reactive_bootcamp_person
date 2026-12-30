package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp;

import com.reactive.bootcamp.person.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.person.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.person.domain.model.Bootcamp;
import com.reactive.bootcamp.person.domain.spi.BootcampGateway;
import com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp.dto.BootcampResponse;
import com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp.mapper.BootcampResponseMapper;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.reactor.bulkhead.operator.BulkheadOperator;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.retry.RetryOperator;
import io.github.resilience4j.retry.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BootcampAdapter implements BootcampGateway {

    private static final String BOOTCAMPS_PATH = "/bootcamps";
    private static final String BOOTCAMP_IDS_PARAM = "bootcampIds";

    private final WebClient bootcampWebClient;
    private final CircuitBreaker bootcampCircuitBreaker;
    private final Bulkhead bootcampBulkhead;
    private final Retry bootcampRetry;
    private final BootcampResponseMapper bootcampResponseMapper;

    @Override
    public Flux<Bootcamp> findBootcampsByIds(Set<Long> bootcampIds) {
        return bootcampWebClient.get()
                .uri(uriBuilder -> uriBuilder.path(BOOTCAMPS_PATH)
                        .queryParam(BOOTCAMP_IDS_PARAM, joinIds(bootcampIds))
                        .build())
                .retrieve()
                .bodyToFlux(BootcampResponse.class)
                .map(bootcampResponseMapper::toModel)
                .collectList()
                .transformDeferred(CircuitBreakerOperator.of(bootcampCircuitBreaker))
                .transformDeferred(BulkheadOperator.of(bootcampBulkhead))
                .transformDeferred(RetryOperator.of(bootcampRetry))
                .onErrorMap(ex -> new TechnicalException(ex, TechnicalMessage.INTERNAL_ERROR))
                .flatMapIterable(Function.identity());
    }

    private String joinIds(Set<Long> ids) {
        return ids.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }
}