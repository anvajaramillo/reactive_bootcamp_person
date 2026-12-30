package com.reactive.bootcamp.person.domain.spi;

import com.reactive.bootcamp.person.domain.model.PersonBootcamps;
import reactor.core.publisher.Mono;

public interface PersonBootcampsPersistencePort {
    Mono<PersonBootcamps> save(PersonBootcamps personBootcamps);
}
