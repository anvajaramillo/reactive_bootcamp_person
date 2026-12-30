package com.reactive.bootcamp.person.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TechnicalMessage {

    OK(200, "Operation completed successfully"),
    CREATED(201, "Resource created successfully"),
    INVALID_PARAMETERS(400, "Bad Parameters, please verify data"),
    NOT_FOUND(404, "Resource not found"),
    ALREADY_EXISTS(409, "Resource already exists"),
    CONFLICT(409, "Operation not allowed by the current state of the resource"),
    INTERNAL_ERROR(500, "Something went wrong, please try again");

    private final int code;
    private final String message;
}