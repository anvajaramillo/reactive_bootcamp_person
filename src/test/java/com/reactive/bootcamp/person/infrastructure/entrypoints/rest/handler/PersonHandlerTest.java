package com.reactive.bootcamp.person.infrastructure.entrypoints.rest.handler;

import com.reactive.bootcamp.person.domain.api.PersonBootcampsServicePort;
import com.reactive.bootcamp.person.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.person.domain.exceptions.BusinessException;
import com.reactive.bootcamp.person.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.person.domain.model.PersonBootcamps;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.PersonRequest;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.PersonResponse;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.mapper.PersonMapper;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.util.APIResponse;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.reactive.function.server.MockServerRequest;
import org.springframework.web.reactive.function.server.EntityResponse;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.stream.Stream;

import static com.reactive.bootcamp.person.domain.model.builder.PersonBootcampsBuilder.aPersonBootcamps;
import static com.reactive.bootcamp.person.domain.model.builder.PersonBuilder.aPerson;
import static com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.builder.PersonRequestBuilder.aPersonRequest;
import static com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.builder.PersonResponseBuilder.aPersonResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonHandlerTest {

    private static final PersonRequest VALID_REQUEST = aPersonRequest().build();
    private static final PersonRequest INVALID_REQUEST = aPersonRequest().withName("").build();
    private static final PersonBootcamps NEW_PERSON_BOOTCAMPS = aPersonBootcamps()
            .withPerson(aPerson().withId(null).build())
            .build();
    private static final PersonBootcamps REGISTERED_PERSON_BOOTCAMPS = aPersonBootcamps().build();
    private static final PersonResponse PERSON_RESPONSE = aPersonResponse().build();
    private static final TechnicalException TECHNICAL_ERROR = new TechnicalException(
            new IllegalStateException("Connection refused"), TechnicalMessage.INTERNAL_ERROR);

    @Mock
    private PersonBootcampsServicePort personBootcampsServicePort;

    @Spy
    private PersonMapper personMapper = Mappers.getMapper(PersonMapper.class);

    @Spy
    private RequestHelper requestHelper = new RequestHelper(
            Validation.buildDefaultValidatorFactory().getValidator());

    @InjectMocks
    private PersonHandler personHandler;

    @Test
    void shouldReturnCreatedWithPersonInBody() {
        when(personBootcampsServicePort.registerPersonBootcamps(NEW_PERSON_BOOTCAMPS))
                .thenReturn(Mono.just(REGISTERED_PERSON_BOOTCAMPS));

        StepVerifier.create(personHandler.registerPerson(createRequest(Mono.just(VALID_REQUEST))))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    assertEquals(HttpStatus.CREATED, response.statusCode());
                    assertEquals(PERSON_RESPONSE, entityResponse.entity());
                })
                .verifyComplete();

        verify(personBootcampsServicePort, times(1)).registerPersonBootcamps(NEW_PERSON_BOOTCAMPS);
    }

    @ParameterizedTest(name = "{0}: {3}")
    @MethodSource("businessErrors")
    void shouldReturnBusinessErrorInBody(HttpStatus status, TechnicalMessage technicalMessage,
                                         String param, String message) {
        when(personBootcampsServicePort.registerPersonBootcamps(NEW_PERSON_BOOTCAMPS))
                .thenReturn(Mono.error(new BusinessException(technicalMessage, message, param)));

        StepVerifier.create(personHandler.registerPerson(createRequest(Mono.just(VALID_REQUEST))))
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    APIResponse body = assertInstanceOf(APIResponse.class, entityResponse.entity());
                    assertEquals(status, response.statusCode());
                    assertEquals(param, body.errors().getFirst().param());
                    assertEquals(message, body.errors().getFirst().message());
                })
                .verifyComplete();
    }

    @Test
    void shouldReturnBadRequestWhenFieldsAreInvalid() {
        assertStatus(Mono.just(INVALID_REQUEST), HttpStatus.BAD_REQUEST);

        verifyNoInteractions(personBootcampsServicePort);
    }

    @Test
    void shouldReturnBadRequestWhenBodyIsMissing() {
        assertStatus(Mono.empty(), HttpStatus.BAD_REQUEST);

        verifyNoInteractions(personBootcampsServicePort);
    }

    @Test
    void shouldReturnInternalErrorWhenServiceFails() {
        when(personBootcampsServicePort.registerPersonBootcamps(NEW_PERSON_BOOTCAMPS))
                .thenReturn(Mono.error(TECHNICAL_ERROR));

        assertStatus(Mono.just(VALID_REQUEST), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private static Stream<Arguments> businessErrors() {
        return Stream.of(
                arguments(HttpStatus.BAD_REQUEST, TechnicalMessage.INVALID_PARAMETERS,
                        "bootcampIds", "Person cannot be enrolled in more than 5 bootcamps"),
                arguments(HttpStatus.NOT_FOUND, TechnicalMessage.NOT_FOUND,
                        "bootcampIds", "One or more bootcamps do not exist"),
                arguments(HttpStatus.CONFLICT, TechnicalMessage.CONFLICT,
                        "bootcampIds", "Bootcamp dates must not overlap"),
                arguments(HttpStatus.CONFLICT, TechnicalMessage.ALREADY_EXISTS,
                        "email", "Person email already exists"));
    }

    private void assertStatus(Mono<PersonRequest> body, HttpStatus expectedStatus) {
        StepVerifier.create(personHandler.registerPerson(createRequest(body)))
                .expectNextMatches(response -> response.statusCode().equals(expectedStatus))
                .verifyComplete();
    }

    private MockServerRequest createRequest(Mono<PersonRequest> body) {
        return MockServerRequest.builder().body(body);
    }
}