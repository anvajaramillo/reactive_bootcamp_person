package com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter;

import com.reactive.bootcamp.person.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.person.domain.exceptions.BusinessException;
import com.reactive.bootcamp.person.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.person.domain.model.PersonBootcamps;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.builder.PersonBootcampEntity;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.builder.PersonEntity;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.mapper.PersonBootcampEntityMapper;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.mapper.PersonEntityMapper;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.repository.PersonBootcampRepository;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.repository.PersonRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static com.reactive.bootcamp.person.domain.model.builder.PersonBootcampsBuilder.aPersonBootcamps;
import static com.reactive.bootcamp.person.domain.model.builder.PersonBuilder.aPerson;
import static com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.builder.PersonBootcampEntityBuilder.aPersonBootcampEntity;
import static com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.builder.PersonEntityBuilder.aPersonEntity;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.ArgumentMatchers.assertArg;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonBootcampAdapterTest {

    private static final PersonBootcamps NEW_PERSON_BOOTCAMPS = aPersonBootcamps()
            .withPerson(aPerson().withId(null).build())
            .build();
    private static final PersonBootcamps SAVED_PERSON_BOOTCAMPS = aPersonBootcamps().build();
    private static final PersonEntity NEW_PERSON_ENTITY = aPersonEntity().withId(null).build();
    private static final PersonEntity PERSON_ENTITY = aPersonEntity().build();
    private static final PersonBootcampEntity NEW_RELATION = aPersonBootcampEntity().withId(null).build();
    private static final PersonBootcampEntity OTHER_NEW_RELATION = aPersonBootcampEntity()
            .withId(null)
            .withBootcampId(2L)
            .build();
    private static final PersonBootcampEntity SAVED_RELATION = aPersonBootcampEntity().build();
    private static final PersonBootcampEntity OTHER_SAVED_RELATION = aPersonBootcampEntity()
            .withId(2L)
            .withBootcampId(2L)
            .build();
    private static final DuplicateKeyException DUPLICATED_EMAIL = new DuplicateKeyException("person_unique");
    private static final DataAccessResourceFailureException DATABASE_ERROR =
            new DataAccessResourceFailureException("Connection refused");

    @Mock
    private PersonRepository personRepository;

    @Mock
    private PersonBootcampRepository personBootcampRepository;

    @Spy
    private PersonEntityMapper personEntityMapper = Mappers.getMapper(PersonEntityMapper.class);

    @Spy
    private PersonBootcampEntityMapper personBootcampEntityMapper =
            Mappers.getMapper(PersonBootcampEntityMapper.class);

    @InjectMocks
    private PersonBootcampAdapter personBootcampAdapter;

    @Test
    void shouldReturnPersonWithGeneratedIdAndBootcamps() {
        mockSavePerson(Mono.just(PERSON_ENTITY));
        mockSaveRelations(Flux.just(SAVED_RELATION, OTHER_SAVED_RELATION));

        StepVerifier.create(personBootcampAdapter.save(NEW_PERSON_BOOTCAMPS))
                .expectNext(SAVED_PERSON_BOOTCAMPS)
                .verifyComplete();
    }

    @Test
    void shouldSavePersonAndOneRelationPerBootcamp() {
        mockSavePerson(Mono.just(PERSON_ENTITY));
        mockSaveRelations(Flux.just(SAVED_RELATION, OTHER_SAVED_RELATION));

        StepVerifier.create(personBootcampAdapter.save(NEW_PERSON_BOOTCAMPS))
                .expectNextCount(1)
                .verifyComplete();

        verify(personRepository, times(1)).save(assertArg(entity -> assertThat(entity)
                .usingRecursiveComparison()
                .isEqualTo(NEW_PERSON_ENTITY)));
        verify(personBootcampRepository, times(1)).saveAll(assertArg(
                (Iterable<PersonBootcampEntity> relations) -> assertThat(relations)
                        .usingRecursiveFieldByFieldElementComparator()
                        .containsExactlyInAnyOrderElementsOf(List.of(NEW_RELATION, OTHER_NEW_RELATION))));
    }

    @Test
    void shouldReturnBusinessExceptionWithoutSavingRelationsWhenEmailIsDuplicated() {
        mockSavePerson(Mono.error(DUPLICATED_EMAIL));

        StepVerifier.create(personBootcampAdapter.save(NEW_PERSON_BOOTCAMPS))
                .expectErrorSatisfies(error -> {
                    BusinessException exception = assertInstanceOf(BusinessException.class, error);
                    assertEquals(TechnicalMessage.ALREADY_EXISTS, exception.getTechnicalMessage());
                    assertEquals("Person email already exists", exception.getMessage());
                    assertEquals("email", exception.getParam());
                })
                .verify();

        verifyNoInteractions(personBootcampRepository);
    }

    @Test
    void shouldReturnTechnicalExceptionWithoutSavingRelationsWhenSavePersonFails() {
        mockSavePerson(Mono.error(DATABASE_ERROR));

        verifyTechnicalError();

        verifyNoInteractions(personBootcampRepository);
    }

    @Test
    void shouldReturnTechnicalExceptionWhenSaveRelationsFails() {
        mockSavePerson(Mono.just(PERSON_ENTITY));
        mockSaveRelations(Flux.error(DATABASE_ERROR));

        verifyTechnicalError();
    }

    private void mockSavePerson(Mono<PersonEntity> result) {
        when(personRepository.save(any(PersonEntity.class))).thenReturn(result);
    }

    private void mockSaveRelations(Flux<PersonBootcampEntity> result) {
        when(personBootcampRepository.saveAll(anyIterable())).thenReturn(result);
    }

    private void verifyTechnicalError() {
        StepVerifier.create(personBootcampAdapter.save(NEW_PERSON_BOOTCAMPS))
                .expectErrorSatisfies(error -> {
                    TechnicalException exception = assertInstanceOf(TechnicalException.class, error);
                    assertEquals(TechnicalMessage.INTERNAL_ERROR, exception.getTechnicalMessage());
                    assertSame(DATABASE_ERROR, exception.getCause());
                })
                .verify();
    }
}