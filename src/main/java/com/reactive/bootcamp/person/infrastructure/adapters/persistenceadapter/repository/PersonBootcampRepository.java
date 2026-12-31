package com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.repository;

import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.BootcampPersonDetailEntity;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.PersonBootcampEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;

import java.util.Set;

public interface PersonBootcampRepository extends R2dbcRepository<PersonBootcampEntity, Long> {

    @Query("""
            SELECT pb.bootcamp_id, pb.person_id, p.name, p.email, p.age
            FROM person_bootcamp pb
            JOIN person p ON p.id = pb.person_id
            WHERE pb.bootcamp_id IN (:bootcampIds)
            """)
    Flux<BootcampPersonDetailEntity> findPeopleByBootcampIds(Set<Long> bootcampIds);
}