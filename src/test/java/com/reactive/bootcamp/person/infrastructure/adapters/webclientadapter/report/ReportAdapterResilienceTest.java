package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report;

import com.reactive.bootcamp.person.domain.model.BootcampPeople;
import com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.mapper.BootcampPeopleMapper;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.publisher.PublisherProbe;

import java.net.ConnectException;
import java.net.URI;
import java.time.Duration;

import static com.reactive.bootcamp.person.domain.model.builder.BootcampPeopleBuilder.aBootcampPeople;
import static com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.config.ReportResilienceConfig.REPORT_INSTANCE;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class ReportAdapterResilienceTest {

    private static final Flux<BootcampPeople> BOOTCAMP_PEOPLE = Flux.just(aBootcampPeople().build());
    private static final String PEOPLE_NOT_SENT = "People not sent to report";
    private static final int MAX_ATTEMPTS = 3;
    private static final RetryConfig RETRY_CONFIG = RetryConfig.custom()
            .maxAttempts(MAX_ATTEMPTS)
            .waitDuration(Duration.ofMillis(1))
            .retryExceptions(WebClientRequestException.class)
            .build();
    private static final WebClientRequestException CONNECTION_ERROR = new WebClientRequestException(
            new ConnectException("Connection refused"), HttpMethod.PATCH,
            URI.create("/reports/bootcamps"), HttpHeaders.EMPTY);

    @Mock
    private ExchangeFunction exchangeFunction;

    private Retry retry;
    private ReportAdapter reportAdapter;

    @BeforeEach
    void setUp() {
        retry = Retry.of(REPORT_INSTANCE, RETRY_CONFIG);
        reportAdapter = new ReportAdapter(WebClient.builder().exchangeFunction(exchangeFunction).build(),
                retry, Mappers.getMapper(BootcampPeopleMapper.class));
    }

    @Test
    void shouldRetryWithoutRepeatingTheQueryUntilReportIsAvailable(CapturedOutput output) {
        PublisherProbe<BootcampPeople> peopleQuery = PublisherProbe.of(BOOTCAMP_PEOPLE);
        when(exchangeFunction.exchange(any()))
                .thenReturn(Mono.error(CONNECTION_ERROR), Mono.error(CONNECTION_ERROR),
                        Mono.just(ClientResponse.create(HttpStatus.NO_CONTENT).build()));

        reportAdapter.sendBootcampPeople(peopleQuery.flux());

        await().until(() -> retry.getMetrics().getNumberOfSuccessfulCallsWithRetryAttempt() == 1);
        verify(exchangeFunction, times(MAX_ATTEMPTS)).exchange(any());
        assertEquals(1, peopleQuery.subscribeCount());
        assertFalse(output.getOut().contains(PEOPLE_NOT_SENT));
    }

    @Test
    void shouldStopRetryingAfterMaxAttempts(CapturedOutput output) {
        when(exchangeFunction.exchange(any())).thenReturn(Mono.error(CONNECTION_ERROR));

        assertPeopleAreNotSent(output);

        assertEquals(1, retry.getMetrics().getNumberOfFailedCallsWithRetryAttempt());
        verify(exchangeFunction, times(MAX_ATTEMPTS)).exchange(any());
    }

    @Test
    void shouldNotRetryWhenReportRespondsWithError(CapturedOutput output) {
        when(exchangeFunction.exchange(any()))
                .thenReturn(Mono.just(ClientResponse.create(HttpStatus.INTERNAL_SERVER_ERROR).build()));

        assertPeopleAreNotSent(output);

        verify(exchangeFunction, times(1)).exchange(any());
    }

    private void assertPeopleAreNotSent(CapturedOutput output) {
        reportAdapter.sendBootcampPeople(BOOTCAMP_PEOPLE);

        await().until(() -> output.getOut().contains(PEOPLE_NOT_SENT));
    }
}