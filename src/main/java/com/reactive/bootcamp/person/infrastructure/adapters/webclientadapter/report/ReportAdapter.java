package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report;

import com.reactive.bootcamp.person.domain.model.BootcampPeople;
import com.reactive.bootcamp.person.domain.spi.ReportGateway;
import com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.mapper.BootcampPeopleMapper;
import io.github.resilience4j.reactor.retry.RetryOperator;
import io.github.resilience4j.retry.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReportAdapter implements ReportGateway {

    private static final String BOOTCAMP_REPORTS_PATH = "/reports/bootcamps";

    private final WebClient reportWebClient;
    private final Retry reportRetry;
    private final BootcampPeopleMapper bootcampPeopleMapper;

    @Override
    public void sendBootcampPeople(Flux<BootcampPeople> bootcampPeople) {
        Mono.defer(bootcampPeople::collectList)
                .flatMap(this::patchReports)
                .subscribeOn(Schedulers.boundedElastic())
                .subscribe(
                        response -> { },
                        error -> log.error("People not sent to report", error));
    }

    private Mono<Void> patchReports(List<BootcampPeople> bootcampPeople) {
        return reportWebClient.patch()
                .uri(BOOTCAMP_REPORTS_PATH)
                .bodyValue(bootcampPeopleMapper.toRequests(bootcampPeople))
                .retrieve()
                .toBodilessEntity()
                .then()
                .transformDeferred(RetryOperator.of(reportRetry));
    }
}