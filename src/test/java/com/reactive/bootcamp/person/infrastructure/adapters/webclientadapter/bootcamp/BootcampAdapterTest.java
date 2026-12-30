package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp;

import com.reactive.bootcamp.person.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.person.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp.mapper.BootcampResponseMapper;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mapstruct.factory.Mappers;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import tools.jackson.databind.json.JsonMapper;

import java.net.ConnectException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import static com.reactive.bootcamp.person.domain.model.builder.BootcampBuilder.aBootcamp;
import static com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp.config.BootcampResilienceConfig.BOOTCAMP_INSTANCE;
import static com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp.dto.builder.BootcampResponseBuilder.aBootcampResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class BootcampAdapterTest {

    private static final JsonMapper JSON_MAPPER = new JsonMapper();
    private static final Long OTHER_BOOTCAMP_ID = 2L;
    private static final Set<Long> BOOTCAMP_IDS = new LinkedHashSet<>(List.of(1L, OTHER_BOOTCAMP_ID));
    private static final String BOOTCAMPS_BODY = JSON_MAPPER.writeValueAsString(List.of(
            aBootcampResponse().build(),
            aBootcampResponse().withId(OTHER_BOOTCAMP_ID).build()));
    private static final String EMPTY_BODY = JSON_MAPPER.writeValueAsString(List.of());
    private static final RetryConfig SINGLE_ATTEMPT = RetryConfig.custom().maxAttempts(1).build();

    @Test
    void shouldReturnAllBootcampsInOneRequest() {
        AtomicReference<ClientRequest> sentRequest = new AtomicReference<>();
        BootcampAdapter bootcampAdapter = createAdapter(request -> {
            sentRequest.set(request);
            return Mono.just(createJsonResponse(BOOTCAMPS_BODY));
        });

        StepVerifier.create(bootcampAdapter.findBootcampsByIds(BOOTCAMP_IDS))
                .expectNext(aBootcamp().build())
                .expectNext(aBootcamp().withId(OTHER_BOOTCAMP_ID).build())
                .verifyComplete();

        assertEquals(HttpMethod.GET, sentRequest.get().method());
        assertEquals("/bootcamps", sentRequest.get().url().getPath());
        assertEquals("bootcampIds=1,2", sentRequest.get().url().getQuery());
    }

    @Test
    void shouldReturnEmptyWhenBootcampsDoNotExist() {
        BootcampAdapter bootcampAdapter = createAdapter(request -> Mono.just(createJsonResponse(EMPTY_BODY)));

        StepVerifier.create(bootcampAdapter.findBootcampsByIds(BOOTCAMP_IDS))
                .verifyComplete();
    }

    @ParameterizedTest
    @EnumSource(value = HttpStatus.class, names = {"BAD_REQUEST", "INTERNAL_SERVER_ERROR"})
    void shouldReturnTechnicalExceptionWhenBootcampRespondsWithError(HttpStatus status) {
        BootcampAdapter bootcampAdapter = createAdapter(
                request -> Mono.just(ClientResponse.create(status).build()));

        verifyTechnicalError(bootcampAdapter);
    }

    @Test
    void shouldReturnTechnicalExceptionWhenBootcampIsUnavailable() {
        BootcampAdapter bootcampAdapter = createAdapter(
                request -> Mono.error(new ConnectException("Connection refused")));

        verifyTechnicalError(bootcampAdapter);
    }

    private BootcampAdapter createAdapter(ExchangeFunction exchangeFunction) {
        return new BootcampAdapter(WebClient.builder().exchangeFunction(exchangeFunction).build(),
                CircuitBreaker.ofDefaults(BOOTCAMP_INSTANCE), Bulkhead.ofDefaults(BOOTCAMP_INSTANCE),
                Retry.of(BOOTCAMP_INSTANCE, SINGLE_ATTEMPT), Mappers.getMapper(BootcampResponseMapper.class));
    }

    private ClientResponse createJsonResponse(String body) {
        return ClientResponse.create(HttpStatus.OK)
                .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .body(body)
                .build();
    }

    private void verifyTechnicalError(BootcampAdapter bootcampAdapter) {
        StepVerifier.create(bootcampAdapter.findBootcampsByIds(BOOTCAMP_IDS))
                .expectErrorSatisfies(error -> {
                    TechnicalException exception = assertInstanceOf(TechnicalException.class, error);
                    assertEquals(TechnicalMessage.INTERNAL_ERROR, exception.getTechnicalMessage());
                })
                .verify();
    }
}