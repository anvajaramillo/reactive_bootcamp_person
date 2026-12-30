package com.reactive.bootcamp.person.infrastructure.entrypoints.rest;

import com.reactive.bootcamp.person.domain.api.PersonBootcampsServicePort;
import com.reactive.bootcamp.person.domain.model.PersonBootcamps;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.PersonRequest;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.handler.PersonHandler;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.mapper.PersonMapper;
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
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static com.reactive.bootcamp.person.domain.model.builder.PersonBootcampsBuilder.aPersonBootcamps;
import static com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.builder.PersonRequestBuilder.aPersonRequest;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouterPersonTest {

    private static final String PERSONS_PATH = "/persons";
    private static final String NAME_REQUIRED = "Person name is required";
    private static final String EMAIL_REQUIRED = "Person email is required";
    private static final String EMAIL_INVALID = "Person email is not valid";
    private static final String AGE_REQUIRED = "Person age is required";
    private static final String AGE_POSITIVE = "Person age must be greater than 0";
    private static final String BOOTCAMP_IDS_REQUIRED = "Bootcamp ids are required";
    private static final String BOOTCAMP_ID_NOT_NULL = "Bootcamp id must not be null";
    private static final PersonBootcamps REGISTERED_PERSON_BOOTCAMPS = aPersonBootcamps().build();

    @Mock
    private PersonBootcampsServicePort personBootcampsServicePort;

    @Spy
    private PersonMapper personMapper = Mappers.getMapper(PersonMapper.class);

    @Spy
    private RequestHelper requestHelper = new RequestHelper(
            Validation.buildDefaultValidatorFactory().getValidator());

    @InjectMocks
    private PersonHandler personHandler;

    @ParameterizedTest(name = "{0}")
    @MethodSource("validRequests")
    void shouldReturnCreatedWhenRequestIsValid(String scenario, PersonRequest request) {
        when(personBootcampsServicePort.registerPersonBootcamps(any(PersonBootcamps.class)))
                .thenReturn(Mono.just(REGISTERED_PERSON_BOOTCAMPS));

        postPerson(request)
                .expectStatus().isCreated()
                .expectHeader().exists("x-message-id")
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.name").isEqualTo("Ana")
                .jsonPath("$.email").isEqualTo("ana@mail.com")
                .jsonPath("$.age").isEqualTo(30)
                .jsonPath("$.bootcampIds.length()").isEqualTo(2);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void shouldReturnBadRequestWhenFieldIsInvalid(String scenario, PersonRequest request,
                                                  String param, String message) {
        postPerson(request)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].code").isEqualTo(400)
                .jsonPath("$.errors[0].param").isEqualTo(param)
                .jsonPath("$.errors[0].message").isEqualTo(message);

        verifyNoInteractions(personBootcampsServicePort);
    }

    @Test
    void shouldReturnAllErrorsWhenAllFieldsAreMissing() {
        postPerson(Map.of())
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(4)
                .jsonPath("$.errors[?(@.param == 'name')].message").isEqualTo(NAME_REQUIRED)
                .jsonPath("$.errors[?(@.param == 'email')].message").isEqualTo(EMAIL_REQUIRED)
                .jsonPath("$.errors[?(@.param == 'age')].message").isEqualTo(AGE_REQUIRED)
                .jsonPath("$.errors[?(@.param == 'bootcampIds')].message").isEqualTo(BOOTCAMP_IDS_REQUIRED);

        verifyNoInteractions(personBootcampsServicePort);
    }

    @Test
    void shouldReturnBothErrorsWhenEmailIsBlank() {
        postPerson(aPersonRequest().withEmail(" ").build())
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(2)
                .jsonPath("$.errors[?(@.message == '" + EMAIL_REQUIRED + "')].param").isEqualTo("email")
                .jsonPath("$.errors[?(@.message == '" + EMAIL_INVALID + "')].param").isEqualTo("email");

        verifyNoInteractions(personBootcampsServicePort);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("unreadableBodies")
    void shouldReturnBadRequestWhenFieldHasInvalidType(String scenario, Map<String, Object> body) {
        postPerson(body)
                .expectStatus().isBadRequest();

        verifyNoInteractions(personBootcampsServicePort);
    }

    private static Stream<Arguments> validRequests() {
        return Stream.of(
                arguments("all fields are present", aPersonRequest().build()),
                arguments("minimum age", aPersonRequest().withAge(1).build()),
                arguments("single bootcamp", aPersonRequest().withBootcampIds(Set.of(1L)).build()),
                arguments("bootcamp limit is validated by the domain",
                        aPersonRequest().withBootcampIds(Set.of(1L, 2L, 3L, 4L, 5L, 6L)).build()));
    }

    private static Stream<Arguments> invalidRequests() {
        return Stream.of(
                arguments("null name", aPersonRequest().withName(null).build(), "name", NAME_REQUIRED),
                arguments("empty name", aPersonRequest().withName("").build(), "name", NAME_REQUIRED),
                arguments("blank name", aPersonRequest().withName(" ").build(), "name", NAME_REQUIRED),
                arguments("null email", aPersonRequest().withEmail(null).build(), "email", EMAIL_REQUIRED),
                arguments("empty email", aPersonRequest().withEmail("").build(), "email", EMAIL_REQUIRED),
                arguments("email without at sign", aPersonRequest().withEmail("ana.mail.com").build(),
                        "email", EMAIL_INVALID),
                arguments("email without domain", aPersonRequest().withEmail("ana@").build(),
                        "email", EMAIL_INVALID),
                arguments("null age", aPersonRequest().withAge(null).build(), "age", AGE_REQUIRED),
                arguments("zero age", aPersonRequest().withAge(0).build(), "age", AGE_POSITIVE),
                arguments("negative age", aPersonRequest().withAge(-1).build(), "age", AGE_POSITIVE),
                arguments("null bootcamp ids", aPersonRequest().withBootcampIds(null).build(),
                        "bootcampIds", BOOTCAMP_IDS_REQUIRED),
                arguments("empty bootcamp ids", aPersonRequest().withBootcampIds(Set.of()).build(),
                        "bootcampIds", BOOTCAMP_IDS_REQUIRED),
                arguments("null bootcamp id",
                        aPersonRequest().withBootcampIds(Collections.singleton(null)).build(),
                        "bootcampIds[].<iterable element>", BOOTCAMP_ID_NOT_NULL));
    }

    private static Stream<Arguments> unreadableBodies() {
        return Stream.of(
                arguments("age is not a number", Map.of("age", "abc")),
                arguments("bootcamp id is not a number", Map.of("bootcampIds", Set.of("abc"))));
    }

    private WebTestClient.ResponseSpec postPerson(Object body) {
        return WebTestClient.bindToRouterFunction(new RouterPerson().personRouterFunction(personHandler))
                .build()
                .post()
                .uri(PERSONS_PATH)
                .bodyValue(body)
                .exchange();
    }
}