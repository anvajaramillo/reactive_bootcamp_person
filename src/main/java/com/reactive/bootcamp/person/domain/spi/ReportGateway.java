package com.reactive.bootcamp.person.domain.spi;

import com.reactive.bootcamp.person.domain.model.BootcampPeople;
import reactor.core.publisher.Flux;

public interface ReportGateway {
    void sendBootcampPeople(Flux<BootcampPeople> bootcampPeople);
}