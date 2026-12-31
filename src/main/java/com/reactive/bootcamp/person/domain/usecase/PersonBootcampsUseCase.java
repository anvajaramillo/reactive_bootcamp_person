package com.reactive.bootcamp.person.domain.usecase;

import com.reactive.bootcamp.person.domain.api.PersonBootcampsServicePort;
import com.reactive.bootcamp.person.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.person.domain.exceptions.BusinessException;
import com.reactive.bootcamp.person.domain.model.Bootcamp;
import com.reactive.bootcamp.person.domain.model.Person;
import com.reactive.bootcamp.person.domain.model.PersonBootcamps;
import com.reactive.bootcamp.person.domain.spi.BootcampGateway;
import com.reactive.bootcamp.person.domain.spi.PersonBootcampsPersistencePort;
import com.reactive.bootcamp.person.domain.spi.ReportGateway;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.IntStream;

import static com.reactive.bootcamp.person.domain.model.Person.aPerson;
import static com.reactive.bootcamp.person.domain.model.PersonBootcamps.aPersonBootcamps;

@RequiredArgsConstructor
public class PersonBootcampsUseCase implements PersonBootcampsServicePort {

    private static final int MAX_BOOTCAMPS = 5;
    private static final String BOOTCAMP_IDS_PARAM = "bootcampIds";
    private static final String MAX_BOOTCAMPS_EXCEEDED = "Person cannot be enrolled in more than 5 bootcamps";
    private static final String BOOTCAMP_NOT_FOUND = "One or more bootcamps do not exist";
    private static final String BOOTCAMPS_OVERLAP = "Bootcamp dates must not overlap";

    private final PersonBootcampsPersistencePort personBootcampsPersistencePort;
    private final BootcampGateway bootcampGateway;
    private final ReportGateway reportGateway;

    @Override
    public Mono<PersonBootcamps> registerPersonBootcamps(PersonBootcamps personBootcamps) {
        return Mono.just(personBootcamps.bootcampIds())
                .doOnNext(this::validateMaxBootcamps)
                .flatMap(this::findBootcamps)
                .doOnNext(this::validateNoOverlap)
                .map(bootcamps -> normalizeEmail(personBootcamps))
                .flatMap(personBootcampsPersistencePort::save)
                .flatMap(this::sendReport);
    }

    private Mono<List<Bootcamp>> findBootcamps(Set<Long> bootcampIds) {
        return bootcampGateway.findBootcampsByIds(bootcampIds)
                .collectList()
                .doOnNext(bootcamps -> validateAllExist(bootcampIds, bootcamps));
    }

    private void validateMaxBootcamps(Set<Long> bootcampIds) {
        if (bootcampIds.size() > MAX_BOOTCAMPS) {
            throw new BusinessException(
                    TechnicalMessage.INVALID_PARAMETERS, MAX_BOOTCAMPS_EXCEEDED, BOOTCAMP_IDS_PARAM);
        }
    }

    private void validateAllExist(Set<Long> bootcampIds, List<Bootcamp> bootcamps) {
        if (bootcamps.size() != bootcampIds.size()) {
            throw new BusinessException(TechnicalMessage.NOT_FOUND, BOOTCAMP_NOT_FOUND, BOOTCAMP_IDS_PARAM);
        }
    }

    private void validateNoOverlap(List<Bootcamp> bootcamps) {
        List<Bootcamp> sortedBootcamps = bootcamps.stream()
                .sorted(Comparator.comparing(Bootcamp::launchDate))
                .toList();

        boolean hasOverlap = IntStream.range(1, sortedBootcamps.size())
                .anyMatch(i -> sortedBootcamps.get(i - 1).overlapsWith(sortedBootcamps.get(i)));

        if (hasOverlap) {
            throw new BusinessException(TechnicalMessage.CONFLICT, BOOTCAMPS_OVERLAP, BOOTCAMP_IDS_PARAM);
        }
    }

    private PersonBootcamps normalizeEmail(PersonBootcamps personBootcamps) {
        Person person = personBootcamps.person();

        return aPersonBootcamps(personBootcamps, aPerson(person, person.email().toLowerCase(Locale.ROOT)));
    }

    private Mono<PersonBootcamps> sendReport(PersonBootcamps personBootcamps) {
        return Mono.fromRunnable(() -> reportGateway.sendBootcampPeople(
                        personBootcampsPersistencePort.findPeopleByBootcampIds(personBootcamps.bootcampIds())))
                .onErrorComplete()
                .thenReturn(personBootcamps);
    }
}