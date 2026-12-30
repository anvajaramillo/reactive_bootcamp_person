package com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.PersonResponse;

import java.util.Set;

public class PersonResponseBuilder {

    private Long id = 1L;
    private String name = "Ana";
    private String email = "ana@mail.com";
    private Integer age = 30;
    private Set<Long> bootcampIds = Set.of(1L, 2L);

    public static PersonResponseBuilder aPersonResponse() {
        return new PersonResponseBuilder();
    }

    public PersonResponseBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public PersonResponseBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public PersonResponseBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public PersonResponseBuilder withAge(Integer age) {
        this.age = age;
        return this;
    }

    public PersonResponseBuilder withBootcampIds(Set<Long> bootcampIds) {
        this.bootcampIds = bootcampIds;
        return this;
    }

    public PersonResponse build() {
        return new PersonResponse(id, name, email, age, bootcampIds);
    }
}