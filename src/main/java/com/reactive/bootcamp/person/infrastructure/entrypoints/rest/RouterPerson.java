package com.reactive.bootcamp.person.infrastructure.entrypoints.rest;

import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.PersonRequest;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.PersonResponse;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.handler.PersonHandler;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.util.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterPerson {

    private static final String PERSONS_PATH = "/persons";

    @Bean
    @RouterOperation(path = PERSONS_PATH, method = RequestMethod.POST, operation = @Operation(
            operationId = "registerPerson",
            summary = "Register a person and enroll them in bootcamps",
            tags = "Persons",
            parameters = @Parameter(
                    in = ParameterIn.HEADER,
                    name = "x-message-id",
                    description = "Request identifier. Generated when it is not sent"),
            requestBody = @RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = PersonRequest.class))),
            responses = {
                    @ApiResponse(responseCode = "201", description = "Person registered and enrolled",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = PersonResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid request or more than 5 bootcamps",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = APIResponse.class))),
                    @ApiResponse(responseCode = "404", description = "One or more bootcamps do not exist",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = APIResponse.class))),
                    @ApiResponse(responseCode = "409", description = "Email already exists or bootcamp dates overlap",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = APIResponse.class))),
                    @ApiResponse(responseCode = "500", description = "Unexpected error",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = APIResponse.class)))
            }))
    public RouterFunction<ServerResponse> personRouterFunction(PersonHandler personHandler) {
        return route(POST(PERSONS_PATH), personHandler::registerPerson);
    }
}