package com.reactive.bootcamp.person.infrastructure.entrypoints.rest.helper;

import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.PersonRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.reactive.function.server.MockServerRequest;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.UUID;

import static com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.builder.PersonRequestBuilder.aPersonRequest;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RequestHelperTest {

    private static final String MESSAGE_ID = "test-001";
    private static final PersonRequest VALID_REQUEST = aPersonRequest().build();
    private static final PersonRequest INVALID_REQUEST = aPersonRequest().withName("").build();

    private final RequestHelper requestHelper = new RequestHelper(
            Validation.buildDefaultValidatorFactory().getValidator());

    @Test
    void shouldReturnBodyWhenItIsValid() {
        StepVerifier.create(getValidBody(Mono.just(VALID_REQUEST)))
                .expectNext(VALID_REQUEST)
                .verifyComplete();
    }

    @Test
    void shouldReturnValidationErrorWhenBodyIsInvalid() {
        StepVerifier.create(getValidBody(Mono.just(INVALID_REQUEST)))
                .expectError(ConstraintViolationException.class)
                .verify();
    }

    @Test
    void shouldReturnInputErrorWhenBodyIsMissing() {
        StepVerifier.create(getValidBody(Mono.empty()))
                .expectErrorSatisfies(error -> {
                    ServerWebInputException exception = assertInstanceOf(ServerWebInputException.class, error);
                    assertEquals("Request body is required", exception.getReason());
                })
                .verify();
    }

    @Test
    void shouldAcceptValidBody() {
        assertDoesNotThrow(() -> requestHelper.validate(VALID_REQUEST));
    }

    @Test
    void shouldThrowExceptionWithViolationsWhenBodyIsInvalid() {
        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class, () -> requestHelper.validate(INVALID_REQUEST));

        assertEquals(1, exception.getConstraintViolations().size());
        ConstraintViolation<?> violation = exception.getConstraintViolations().iterator().next();
        assertEquals("name", violation.getPropertyPath().toString());
        assertEquals("Person name is required", violation.getMessage());
    }

    @Test
    void shouldReturnMessageIdFromHeader() {
        MockServerRequest request = MockServerRequest.builder().header("x-message-id", MESSAGE_ID).build();

        assertEquals(MESSAGE_ID, requestHelper.getMessageId(request));
    }

    @Test
    void shouldGenerateMessageIdWhenHeaderIsMissing() {
        MockServerRequest request = MockServerRequest.builder().build();

        String messageId = requestHelper.getMessageId(request);

        assertDoesNotThrow(() -> UUID.fromString(messageId));
    }

    private Mono<PersonRequest> getValidBody(Mono<PersonRequest> body) {
        return requestHelper.getValidBody(MockServerRequest.builder().body(body), PersonRequest.class);
    }
}