package com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter;

import com.reactive.bootcamp.person.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.person.domain.exceptions.BusinessException;
import com.reactive.bootcamp.person.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.person.domain.model.BootcampPeople;
import com.reactive.bootcamp.person.domain.model.PersonBootcamps;
import com.reactive.bootcamp.person.domain.spi.PersonBootcampsPersistencePort;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.BootcampPersonDetailEntity;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.PersonBootcampEntity;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.PersonEntity;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.mapper.PersonBootcampEntityMapper;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.mapper.PersonEntityMapper;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.repository.PersonBootcampRepository;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.reactive.bootcamp.person.domain.model.PersonBootcamps.aPersonBootcamps;

@Component
@RequiredArgsConstructor
public class PersonBootcampAdapter implements PersonBootcampsPersistencePort {

    private static final String EMAIL_PARAM = "email";
    private static final String EMAIL_ALREADY_EXISTS = "Person email already exists";

    private final PersonRepository personRepository;
    private final PersonBootcampRepository personBootcampRepository;
    private final PersonEntityMapper personEntityMapper;
    private final PersonBootcampEntityMapper personBootcampEntityMapper;

    @Override
    @Transactional
    public Mono<PersonBootcamps> save(PersonBootcamps personBootcamps) {
        return personRepository.save(personEntityMapper.toEntity(personBootcamps.person()))
                .flatMap(savedPerson -> saveBootcamps(savedPerson, personBootcamps.bootcampIds()))
                .map(personEntityMapper::toModel)
                .map(savedPerson -> aPersonBootcamps(personBootcamps, savedPerson))
                .onErrorMap(DuplicateKeyException.class, ex -> new BusinessException(
                        TechnicalMessage.ALREADY_EXISTS, EMAIL_ALREADY_EXISTS, EMAIL_PARAM))
                .onErrorMap(DataAccessException.class, ex -> new TechnicalException(
                        ex, TechnicalMessage.INTERNAL_ERROR));
    }

    @Override
    public Flux<BootcampPeople> findPeopleByBootcampIds(Set<Long> bootcampIds) {
        return personBootcampRepository.findPeopleByBootcampIds(bootcampIds)
                .collect(Collectors.groupingBy(
                        BootcampPersonDetailEntity::bootcampId,
                        Collectors.mapping(personBootcampEntityMapper::toPerson, Collectors.toList())))
                .flatMapIterable(Map::entrySet)
                .map(entry -> personBootcampEntityMapper.toBootcampPeople(entry.getKey(), entry.getValue()))
                .onErrorMap(DataAccessException.class, ex -> new TechnicalException(
                        ex, TechnicalMessage.INTERNAL_ERROR));
    }

    private Mono<PersonEntity> saveBootcamps(PersonEntity savedPerson, Set<Long> bootcampIds) {
        List<PersonBootcampEntity> personBootcamps = bootcampIds.stream()
                .map(bootcampId -> personBootcampEntityMapper.toEntity(savedPerson.getId(), bootcampId))
                .toList();

        return personBootcampRepository.saveAll(personBootcamps)
                .then(Mono.just(savedPerson));
    }
}