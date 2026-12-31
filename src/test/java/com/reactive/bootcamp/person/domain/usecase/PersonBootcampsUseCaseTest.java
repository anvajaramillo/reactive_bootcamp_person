package com.reactive.bootcamp.person.domain.usecase;

import com.reactive.bootcamp.person.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.person.domain.exceptions.BusinessException;
import com.reactive.bootcamp.person.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.person.domain.model.Bootcamp;
import com.reactive.bootcamp.person.domain.model.BootcampPeople;
import com.reactive.bootcamp.person.domain.model.Person;
import com.reactive.bootcamp.person.domain.model.PersonBootcamps;
import com.reactive.bootcamp.person.domain.spi.BootcampGateway;
import com.reactive.bootcamp.person.domain.spi.PersonBootcampsPersistencePort;
import com.reactive.bootcamp.person.domain.spi.ReportGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import reactor.test.publisher.PublisherProbe;

import java.time.LocalDate;
import java.util.Set;

import static com.reactive.bootcamp.person.domain.model.builder.BootcampBuilder.aBootcamp;
import static com.reactive.bootcamp.person.domain.model.builder.BootcampPeopleBuilder.aBootcampPeople;
import static com.reactive.bootcamp.person.domain.model.builder.PersonBootcampsBuilder.aPersonBootcamps;
import static com.reactive.bootcamp.person.domain.model.builder.PersonBuilder.aPerson;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonBootcampsUseCaseTest {

    private static final String BOOTCAMP_IDS_PARAM = "bootcampIds";
    private static final String BOOTCAMPS_OVERLAP = "Bootcamp dates must not overlap";
    private static final Set<Long> BOOTCAMP_IDS = Set.of(1L, 2L);
    private static final Set<Long> MAX_BOOTCAMP_IDS = Set.of(1L, 2L, 3L, 4L, 5L);
    private static final Bootcamp BOOTCAMP = aBootcamp().build();
    private static final Flux<BootcampPeople> BOOTCAMP_PEOPLE = Flux.just(aBootcampPeople().build());
    private static final Bootcamp CONSECUTIVE_BOOTCAMP = aBootcamp()
            .withId(2L)
            .withLaunchDate(LocalDate.of(2027, 2, 11))
            .build();
    private static final Bootcamp BOOTCAMP_SHARING_LAST_DAY = aBootcamp()
            .withId(2L)
            .withLaunchDate(LocalDate.of(2027, 2, 10))
            .build();
    private static final Bootcamp BOOTCAMP_CONTAINING_OTHER = aBootcamp()
            .withId(2L)
            .withLaunchDate(LocalDate.of(2027, 1, 1))
            .withDurationDays(90)
            .build();
    private static final Person NEW_PERSON = aPerson().withId(null).build();
    private static final PersonBootcamps NEW_PERSON_BOOTCAMPS = aPersonBootcamps()
            .withPerson(NEW_PERSON)
            .build();
    private static final PersonBootcamps NEW_PERSON_WITH_UPPERCASE_EMAIL = aPersonBootcamps()
            .withPerson(aPerson().withId(null).withEmail("Ana@Mail.COM").build())
            .build();
    private static final PersonBootcamps NEW_PERSON_WITH_MAX_BOOTCAMPS = aPersonBootcamps()
            .withPerson(NEW_PERSON)
            .withBootcampIds(MAX_BOOTCAMP_IDS)
            .build();
    private static final PersonBootcamps NEW_PERSON_WITH_TOO_MANY_BOOTCAMPS = aPersonBootcamps()
            .withBootcampIds(Set.of(1L, 2L, 3L, 4L, 5L, 6L))
            .build();
    private static final PersonBootcamps SAVED_PERSON_BOOTCAMPS = aPersonBootcamps().build();
    private static final PersonBootcamps SAVED_PERSON_WITH_MAX_BOOTCAMPS = aPersonBootcamps()
            .withBootcampIds(MAX_BOOTCAMP_IDS)
            .build();
    private static final BusinessException DUPLICATED_EMAIL = new BusinessException(
            TechnicalMessage.ALREADY_EXISTS, "Person email already exists", "email");
    private static final TechnicalException TECHNICAL_ERROR = new TechnicalException(
            new IllegalStateException("Connection refused"), TechnicalMessage.INTERNAL_ERROR);

    @Mock
    private PersonBootcampsPersistencePort personBootcampsPersistencePort;

    @Mock
    private BootcampGateway bootcampGateway;

    @Mock
    private ReportGateway reportGateway;

    @InjectMocks
    private PersonBootcampsUseCase personBootcampsUseCase;

    @Test
    void shouldReturnSavedPersonWhenBootcampsAreConsecutive() {
        mockBootcamps(BOOTCAMP, CONSECUTIVE_BOOTCAMP);
        when(personBootcampsPersistencePort.save(NEW_PERSON_BOOTCAMPS)).thenReturn(Mono.just(SAVED_PERSON_BOOTCAMPS));

        StepVerifier.create(personBootcampsUseCase.registerPersonBootcamps(NEW_PERSON_BOOTCAMPS))
                .expectNext(SAVED_PERSON_BOOTCAMPS)
                .verifyComplete();
    }

    @Test
    void shouldSaveEmailInLowerCaseWhenItHasUpperCase() {
        mockBootcamps(BOOTCAMP, CONSECUTIVE_BOOTCAMP);
        when(personBootcampsPersistencePort.save(NEW_PERSON_BOOTCAMPS)).thenReturn(Mono.just(SAVED_PERSON_BOOTCAMPS));

        StepVerifier.create(personBootcampsUseCase.registerPersonBootcamps(NEW_PERSON_WITH_UPPERCASE_EMAIL))
                .expectNext(SAVED_PERSON_BOOTCAMPS)
                .verifyComplete();

        verify(personBootcampsPersistencePort, times(1)).save(NEW_PERSON_BOOTCAMPS);
    }

    @Test
    void shouldReturnSavedPersonWhenThereAreExactlyFiveBootcamps() {
        when(bootcampGateway.findBootcampsByIds(MAX_BOOTCAMP_IDS)).thenReturn(createMonthlyBootcamps());
        when(personBootcampsPersistencePort.save(NEW_PERSON_WITH_MAX_BOOTCAMPS))
                .thenReturn(Mono.just(SAVED_PERSON_WITH_MAX_BOOTCAMPS));

        StepVerifier.create(personBootcampsUseCase.registerPersonBootcamps(NEW_PERSON_WITH_MAX_BOOTCAMPS))
                .expectNext(SAVED_PERSON_WITH_MAX_BOOTCAMPS)
                .verifyComplete();
    }

    @Test
    void shouldReturnErrorWithoutCallingBootcampWhenThereAreMoreThanFiveBootcamps() {
        verifyBusinessError(NEW_PERSON_WITH_TOO_MANY_BOOTCAMPS, TechnicalMessage.INVALID_PARAMETERS,
                "Person cannot be enrolled in more than 5 bootcamps");

        verifyNoInteractions(bootcampGateway);
    }

    @Test
    void shouldReturnErrorWhenABootcampDoesNotExist() {
        mockBootcamps(BOOTCAMP);

        verifyBusinessError(NEW_PERSON_BOOTCAMPS, TechnicalMessage.NOT_FOUND,
                "One or more bootcamps do not exist");
    }

    @Test
    void shouldReturnErrorWhenBootcampsShareOneDay() {
        mockBootcamps(BOOTCAMP, BOOTCAMP_SHARING_LAST_DAY);

        verifyBusinessError(NEW_PERSON_BOOTCAMPS, TechnicalMessage.CONFLICT, BOOTCAMPS_OVERLAP);
    }

    @Test
    void shouldReturnErrorWhenABootcampContainsAnotherAndTheyAreNotSorted() {
        mockBootcamps(BOOTCAMP, BOOTCAMP_CONTAINING_OTHER);

        verifyBusinessError(NEW_PERSON_BOOTCAMPS, TechnicalMessage.CONFLICT, BOOTCAMPS_OVERLAP);
    }

    @Test
    void shouldReturnTechnicalErrorWithoutSavingWhenBootcampIsNotAvailable() {
        when(bootcampGateway.findBootcampsByIds(BOOTCAMP_IDS)).thenReturn(Flux.error(TECHNICAL_ERROR));

        StepVerifier.create(personBootcampsUseCase.registerPersonBootcamps(NEW_PERSON_BOOTCAMPS))
                .expectErrorMatches(error -> error == TECHNICAL_ERROR)
                .verify();

        verifyNoInteractions(personBootcampsPersistencePort);
    }

    @Test
    void shouldReturnErrorWhenEmailAlreadyExists() {
        mockBootcamps(BOOTCAMP, CONSECUTIVE_BOOTCAMP);
        when(personBootcampsPersistencePort.save(NEW_PERSON_BOOTCAMPS)).thenReturn(Mono.error(DUPLICATED_EMAIL));

        StepVerifier.create(personBootcampsUseCase.registerPersonBootcamps(NEW_PERSON_BOOTCAMPS))
                .expectErrorMatches(error -> error == DUPLICATED_EMAIL)
                .verify();
    }

    @Test
    void shouldSendBootcampPeopleWithoutRunningTheQueryWhenPersonIsRegistered() {
        PublisherProbe<BootcampPeople> peopleQuery = PublisherProbe.of(BOOTCAMP_PEOPLE);
        Flux<BootcampPeople> bootcampPeople = peopleQuery.flux();
        mockBootcamps(BOOTCAMP, CONSECUTIVE_BOOTCAMP);
        when(personBootcampsPersistencePort.save(NEW_PERSON_BOOTCAMPS)).thenReturn(Mono.just(SAVED_PERSON_BOOTCAMPS));
        when(personBootcampsPersistencePort.findPeopleByBootcampIds(BOOTCAMP_IDS)).thenReturn(bootcampPeople);

        StepVerifier.create(personBootcampsUseCase.registerPersonBootcamps(NEW_PERSON_BOOTCAMPS))
                .expectNext(SAVED_PERSON_BOOTCAMPS)
                .verifyComplete();

        verify(reportGateway, times(1)).sendBootcampPeople(bootcampPeople);
        peopleQuery.assertWasNotSubscribed();
    }

    @Test
    void shouldReturnSavedPersonWhenBootcampPeopleCannotBeSent() {
        mockBootcamps(BOOTCAMP, CONSECUTIVE_BOOTCAMP);
        when(personBootcampsPersistencePort.save(NEW_PERSON_BOOTCAMPS)).thenReturn(Mono.just(SAVED_PERSON_BOOTCAMPS));
        when(personBootcampsPersistencePort.findPeopleByBootcampIds(BOOTCAMP_IDS)).thenReturn(BOOTCAMP_PEOPLE);
        doThrow(TECHNICAL_ERROR).when(reportGateway).sendBootcampPeople(BOOTCAMP_PEOPLE);

        StepVerifier.create(personBootcampsUseCase.registerPersonBootcamps(NEW_PERSON_BOOTCAMPS))
                .expectNext(SAVED_PERSON_BOOTCAMPS)
                .verifyComplete();

        verify(reportGateway, times(1)).sendBootcampPeople(BOOTCAMP_PEOPLE);
    }

    @Test
    void shouldNotSendBootcampPeopleWhenPersonCannotBeSaved() {
        mockBootcamps(BOOTCAMP, CONSECUTIVE_BOOTCAMP);
        when(personBootcampsPersistencePort.save(NEW_PERSON_BOOTCAMPS)).thenReturn(Mono.error(DUPLICATED_EMAIL));

        StepVerifier.create(personBootcampsUseCase.registerPersonBootcamps(NEW_PERSON_BOOTCAMPS))
                .expectErrorMatches(error -> error == DUPLICATED_EMAIL)
                .verify();

        verifyNoInteractions(reportGateway);
    }

    private void mockBootcamps(Bootcamp... bootcamps) {
        when(bootcampGateway.findBootcampsByIds(BOOTCAMP_IDS)).thenReturn(Flux.just(bootcamps));
    }

    private Flux<Bootcamp> createMonthlyBootcamps() {
        return Flux.fromIterable(MAX_BOOTCAMP_IDS)
                .map(id -> aBootcamp()
                        .withId(id)
                        .withLaunchDate(BOOTCAMP.launchDate().plusMonths(id))
                        .build());
    }

    private void verifyBusinessError(PersonBootcamps personBootcamps, TechnicalMessage technicalMessage,
                                     String message) {
        StepVerifier.create(personBootcampsUseCase.registerPersonBootcamps(personBootcamps))
                .expectErrorSatisfies(error -> {
                    BusinessException exception = assertInstanceOf(BusinessException.class, error);
                    assertEquals(technicalMessage, exception.getTechnicalMessage());
                    assertEquals(message, exception.getMessage());
                    assertEquals(BOOTCAMP_IDS_PARAM, exception.getParam());
                })
                .verify();

        verifyNoInteractions(personBootcampsPersistencePort);
    }
}