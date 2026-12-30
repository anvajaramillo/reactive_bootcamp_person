package com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.repository;

import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.builder.PersonEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

public interface PersonRepository extends R2dbcRepository<PersonEntity, Long> {
}