package com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Set;

public record PersonRequest(

        @NotBlank(message = "Person name is required")
        String name,

        @NotBlank(message = "Person email is required")
        @Email(message = "Person email is not valid")
        String email,

        @NotNull(message = "Person age is required")
        @Positive(message = "Person age must be greater than 0")
        Integer age,

        @NotEmpty(message = "Bootcamp ids are required")
        Set<@NotNull(message = "Bootcamp id must not be null") Long> bootcampIds) {
}