package com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.builder;

import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.PersonBootcampEntity;

public class PersonBootcampEntityBuilder {

    private Long id = 1L;
    private Long personId = 1L;
    private Long bootcampId = 1L;

    public static PersonBootcampEntityBuilder aPersonBootcampEntity() {
        return new PersonBootcampEntityBuilder();
    }

    public PersonBootcampEntityBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public PersonBootcampEntityBuilder withPersonId(Long personId) {
        this.personId = personId;
        return this;
    }

    public PersonBootcampEntityBuilder withBootcampId(Long bootcampId) {
        this.bootcampId = bootcampId;
        return this;
    }

    public PersonBootcampEntity build() {
        return new PersonBootcampEntity(id, personId, bootcampId);
    }
}