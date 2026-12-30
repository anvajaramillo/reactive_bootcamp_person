package com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.repository;

import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.builder.PersonBootcampEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

public interface PersonBootcampRepository extends R2dbcRepository<PersonBootcampEntity, Long> {
}