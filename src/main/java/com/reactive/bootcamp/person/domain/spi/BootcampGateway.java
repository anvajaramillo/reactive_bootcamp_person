package com.reactive.bootcamp.person.domain.spi;

import com.reactive.bootcamp.person.domain.model.Bootcamp;
import reactor.core.publisher.Flux;

import java.util.Set;

public interface BootcampGateway {
    Flux<Bootcamp> findBootcampsByIds(Set<Long> bootcampIds);
}