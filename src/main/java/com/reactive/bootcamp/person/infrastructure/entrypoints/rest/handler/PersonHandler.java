package com.reactive.bootcamp.person.infrastructure.entrypoints.rest.handler;

import com.reactive.bootcamp.person.domain.api.PersonBootcampsServicePort;
import com.reactive.bootcamp.person.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.PersonRequest;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.factory.ResponseFactory;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.mapper.PersonMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class PersonHandler {

    private final PersonBootcampsServicePort personBootcampsServicePort;
    private final PersonMapper personMapper;
    private final RequestHelper requestHelper;

    public Mono<ServerResponse> registerPerson(ServerRequest request) {
        String messageId = requestHelper.getMessageId(request);
        return requestHelper.getValidBody(request, PersonRequest.class)
                .map(personMapper::toModel)
                .flatMap(personBootcampsServicePort::registerPersonBootcamps)
                .map(personMapper::toResponse)
                .flatMap(response -> ResponseFactory.buildSuccessResponse(
                        TechnicalMessage.CREATED, messageId, response))
                .onErrorResume(ex -> ErrorHandler.handle(ex, messageId));
    }
}