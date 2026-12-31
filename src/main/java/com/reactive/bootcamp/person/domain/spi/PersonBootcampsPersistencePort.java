package com.reactive.bootcamp.person.domain.spi;

import com.reactive.bootcamp.person.domain.model.BootcampPeople;
import com.reactive.bootcamp.person.domain.model.PersonBootcamps;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Set;

public interface PersonBootcampsPersistencePort {
    Mono<PersonBootcamps> save(PersonBootcamps personBootcamps);

    Flux<BootcampPeople> findPeopleByBootcampIds(Set<Long> bootcampIds);
}