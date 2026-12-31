package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report;

import com.reactive.bootcamp.person.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.person.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.person.domain.model.BootcampPeople;
import com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.mapper.BootcampPeopleMapper;
import io.github.resilience4j.retry.Retry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.client.reactive.MockClientHttpRequest;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static com.reactive.bootcamp.person.domain.model.builder.BootcampPeopleBuilder.aBootcampPeople;
import static com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.config.ReportResilienceConfig.REPORT_INSTANCE;
import static com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.dto.builder.BootcampPeopleRequestBuilder.aBootcampPeopleRequest;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class ReportAdapterTest {

    private static final Long OTHER_BOOTCAMP_ID = 2L;
    private static final Flux<BootcampPeople> BOOTCAMP_PEOPLE = Flux.just(
            aBootcampPeople().build(),
            aBootcampPeople().withBootcampId(OTHER_BOOTCAMP_ID).build());
    private static final String EXPECTED_BODY = new JsonMapper().writeValueAsString(List.of(
            aBootcampPeopleRequest().build(),
            aBootcampPeopleRequest().withBootcampId(OTHER_BOOTCAMP_ID).build()));
    private static final TechnicalException DATABASE_ERROR = new TechnicalException(
            new IllegalStateException("Connection refused"), TechnicalMessage.INTERNAL_ERROR);
    private static final String PEOPLE_NOT_SENT = "People not sent to report";
    private static final long MAX_WAIT_MILLIS = 5000;

    @Mock
    private ExchangeFunction exchangeFunction;

    @Captor
    private ArgumentCaptor<ClientRequest> requestCaptor;

    private ReportAdapter reportAdapter;

    @BeforeEach
    void setUp() {
        reportAdapter = new ReportAdapter(WebClient.builder().exchangeFunction(exchangeFunction).build(),
                Retry.ofDefaults(REPORT_INSTANCE), Mappers.getMapper(BootcampPeopleMapper.class));
    }

    @Test
    void shouldSendPeopleOfAllBootcampsInOneRequest() {
        mockReportResponse(HttpStatus.NO_CONTENT);

        reportAdapter.sendBootcampPeople(BOOTCAMP_PEOPLE);

        verify(exchangeFunction, timeout(MAX_WAIT_MILLIS).times(1)).exchange(requestCaptor.capture());
        ClientRequest sentRequest = requestCaptor.getValue();
        assertEquals(HttpMethod.PATCH, sentRequest.method());
        assertEquals("/reports/bootcamps", sentRequest.url().getPath());
        StepVerifier.create(readBody(sentRequest))
                .expectNext(EXPECTED_BODY)
                .verifyComplete();
    }

    @Test
    void shouldOnlyLogErrorWhenReportFails(CapturedOutput output) {
        mockReportResponse(HttpStatus.INTERNAL_SERVER_ERROR);

        assertDoesNotThrow(() -> reportAdapter.sendBootcampPeople(BOOTCAMP_PEOPLE));

        assertErrorIsLogged(output);
    }

    @Test
    void shouldOnlyLogErrorWithoutCallingReportWhenQueryFails(CapturedOutput output) {
        assertDoesNotThrow(() -> reportAdapter.sendBootcampPeople(Flux.error(DATABASE_ERROR)));

        assertErrorIsLogged(output);
        verifyNoInteractions(exchangeFunction);
    }

    private void mockReportResponse(HttpStatus status) {
        when(exchangeFunction.exchange(any())).thenReturn(Mono.just(ClientResponse.create(status).build()));
    }

    private void assertErrorIsLogged(CapturedOutput output) {
        await().until(() -> output.getOut().contains(PEOPLE_NOT_SENT));
    }

    private Mono<String> readBody(ClientRequest request) {
        MockClientHttpRequest httpRequest = new MockClientHttpRequest(request.method(), request.url());

        return request.writeTo(httpRequest, ExchangeStrategies.withDefaults())
                .then(Mono.defer(httpRequest::getBodyAsString));
    }
}