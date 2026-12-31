package com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity;

public record BootcampPersonDetailEntity(Long bootcampId, Long personId, String name, String email, Integer age) {
}