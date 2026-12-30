package com.reactive.bootcamp.person.domain.api;

import com.reactive.bootcamp.person.domain.model.PersonBootcamps;
import reactor.core.publisher.Mono;

public interface PersonBootcampsServicePort {
    Mono<PersonBootcamps> registerPersonBootcamps(PersonBootcamps enrollment);
}
