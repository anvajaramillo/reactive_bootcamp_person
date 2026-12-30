package com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto;

import java.util.Set;

public record PersonResponse(Long id, String name, String email, Integer age, Set<Long> bootcampIds) {
}