package com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.PersonRequest;

import java.util.Set;

public class PersonRequestBuilder {

    private String name = "Ana";
    private String email = "ana@mail.com";
    private Integer age = 30;
    private Set<Long> bootcampIds = Set.of(1L, 2L);

    public static PersonRequestBuilder aPersonRequest() {
        return new PersonRequestBuilder();
    }

    public PersonRequestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public PersonRequestBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public PersonRequestBuilder withAge(Integer age) {
        this.age = age;
        return this;
    }

    public PersonRequestBuilder withBootcampIds(Set<Long> bootcampIds) {
        this.bootcampIds = bootcampIds;
        return this;
    }

    public PersonRequest build() {
        return new PersonRequest(name, email, age, bootcampIds);
    }
}