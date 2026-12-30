package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp;

import com.reactive.bootcamp.person.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp.mapper.BootcampResponseMapper;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadConfig;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import tools.jackson.databind.json.JsonMapper;

import java.net.ConnectException;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Set;

import static com.reactive.bootcamp.person.domain.model.builder.BootcampBuilder.aBootcamp;
import static com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp.config.BootcampResilienceConfig.BOOTCAMP_INSTANCE;
import static com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp.dto.builder.BootcampResponseBuilder.aBootcampResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BootcampAdapterResilienceTest {

    private static final JsonMapper JSON_MAPPER = new JsonMapper();
    private static final Set<Long> BOOTCAMP_IDS = Set.of(1L);
    private static final int MAX_CONCURRENT_CALLS = 1;
    private static final BulkheadConfig BULKHEAD_CONFIG = BulkheadConfig.custom()
            .maxConcurrentCalls(MAX_CONCURRENT_CALLS)
            .build();
    private static final int MINIMUM_CALLS = 5;
    private static final CircuitBreakerConfig CIRCUIT_BREAKER_CONFIG = CircuitBreakerConfig.custom()
            .minimumNumberOfCalls(MINIMUM_CALLS)
            .build();
    private static final int MAX_ATTEMPTS = 3;
    private static final RetryConfig RETRY_CONFIG = RetryConfig.custom()
            .maxAttempts(MAX_ATTEMPTS)
            .waitDuration(Duration.ofMillis(1))
            .retryExceptions(WebClientRequestException.class)
            .build();
    private static final WebClientRequestException CONNECTION_ERROR = new WebClientRequestException(
            new ConnectException("Connection refused"), HttpMethod.GET,
            URI.create("/bootcamps"), HttpHeaders.EMPTY);
    private static final String BOOTCAMPS_BODY = JSON_MAPPER.writeValueAsString(
            List.of(aBootcampResponse().build()));

    @Mock
    private ExchangeFunction exchangeFunction;

    private CircuitBreaker circuitBreaker;
    private Bulkhead bulkhead;
    private BootcampAdapter bootcampAdapter;

    @BeforeEach
    void setUp() {
        circuitBreaker = CircuitBreaker.of(BOOTCAMP_INSTANCE, CIRCUIT_BREAKER_CONFIG);
        bulkhead = Bulkhead.of(BOOTCAMP_INSTANCE, BULKHEAD_CONFIG);
        bootcampAdapter = new BootcampAdapter(
                WebClient.builder().exchangeFunction(exchangeFunction).build(), circuitBreaker, bulkhead,
                Retry.of(BOOTCAMP_INSTANCE, RETRY_CONFIG), Mappers.getMapper(BootcampResponseMapper.class));
    }

    @Test
    void shouldRecordSuccessAndReleaseBulkheadWhenBootcampResponds() {
        when(exchangeFunction.exchange(any())).thenReturn(Mono.just(createBootcampsResponse()));

        verifyBootcampIsReturned();

        assertEquals(1, circuitBreaker.getMetrics().getNumberOfSuccessfulCalls());
        assertBulkheadIsReleased();
    }

    @Test
    void shouldRecordFailureWithoutRetryingWhenBootcampRespondsWithError() {
        mockServerError();

        verifyTechnicalError(WebClientResponseException.InternalServerError.class);

        assertEquals(1, circuitBreaker.getMetrics().getNumberOfFailedCalls());
        verify(exchangeFunction, times(1)).exchange(any());
        assertBulkheadIsReleased();
    }

    @Test
    void shouldRetryUntilBootcampIsAvailable() {
        when(exchangeFunction.exchange(any())).thenReturn(
                Mono.error(CONNECTION_ERROR), Mono.error(CONNECTION_ERROR), Mono.just(createBootcampsResponse()));

        verifyBootcampIsReturned();

        verify(exchangeFunction, times(MAX_ATTEMPTS)).exchange(any());
    }

    @Test
    void shouldStopRetryingAfterMaxAttempts() {
        when(exchangeFunction.exchange(any())).thenReturn(Mono.error(CONNECTION_ERROR));

        verifyTechnicalError(WebClientRequestException.class);

        assertEquals(MAX_ATTEMPTS, circuitBreaker.getMetrics().getNumberOfFailedCalls());
        verify(exchangeFunction, times(MAX_ATTEMPTS)).exchange(any());
        assertBulkheadIsReleased();
    }

    @Test
    void shouldOpenCircuitBreakerWhenBootcampKeepsFailing() {
        mockServerError();

        for (int call = 0; call < MINIMUM_CALLS; call++) {
            verifyTechnicalError(WebClientResponseException.InternalServerError.class);
        }
        verifyTechnicalError(CallNotPermittedException.class);

        assertEquals(CircuitBreaker.State.OPEN, circuitBreaker.getState());
        verify(exchangeFunction, times(MINIMUM_CALLS)).exchange(any());
    }

    @Test
    void shouldNotCallBootcampWhenCircuitBreakerIsOpen() {
        circuitBreaker.transitionToOpenState();

        verifyTechnicalError(CallNotPermittedException.class);

        verifyNoInteractions(exchangeFunction);
        assertBulkheadIsReleased();
    }

    @Test
    void shouldNotCallBootcampWhenBulkheadIsFull() {
        bulkhead.acquirePermission();

        verifyTechnicalError(BulkheadFullException.class);

        verifyNoInteractions(exchangeFunction);
        assertEquals(0, circuitBreaker.getMetrics().getNumberOfFailedCalls());
    }

    private void mockServerError() {
        when(exchangeFunction.exchange(any())).thenAnswer(
                invocation -> Mono.just(ClientResponse.create(HttpStatus.INTERNAL_SERVER_ERROR).build()));
    }

    private ClientResponse createBootcampsResponse() {
        return ClientResponse.create(HttpStatus.OK)
                .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .body(BOOTCAMPS_BODY)
                .build();
    }

    private void verifyBootcampIsReturned() {
        StepVerifier.create(bootcampAdapter.findBootcampsByIds(BOOTCAMP_IDS))
                .expectNext(aBootcamp().build())
                .verifyComplete();
    }

    private void verifyTechnicalError(Class<? extends Throwable> expectedCause) {
        StepVerifier.create(bootcampAdapter.findBootcampsByIds(BOOTCAMP_IDS))
                .expectErrorSatisfies(error -> {
                    assertInstanceOf(TechnicalException.class, error);
                    assertInstanceOf(expectedCause, error.getCause());
                })
                .verify();
    }

    private void assertBulkheadIsReleased() {
        assertEquals(MAX_CONCURRENT_CALLS, bulkhead.getMetrics().getAvailableConcurrentCalls());
    }
}