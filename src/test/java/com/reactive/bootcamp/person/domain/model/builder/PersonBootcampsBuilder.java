package com.reactive.bootcamp.person.domain.model.builder;

import com.reactive.bootcamp.person.domain.model.Person;
import com.reactive.bootcamp.person.domain.model.PersonBootcamps;

import java.util.Set;

import static com.reactive.bootcamp.person.domain.model.builder.PersonBuilder.aPerson;

public class PersonBootcampsBuilder {

    private Person person = aPerson().build();
    private Set<Long> bootcampIds = Set.of(1L, 2L);

    public static PersonBootcampsBuilder aPersonBootcamps() {
        return new PersonBootcampsBuilder();
    }

    public PersonBootcampsBuilder withPerson(Person person) {
        this.person = person;
        return this;
    }

    public PersonBootcampsBuilder withBootcampIds(Set<Long> bootcampIds) {
        this.bootcampIds = bootcampIds;
        return this;
    }

    public PersonBootcamps build() {
        return new PersonBootcamps(person, bootcampIds);
    }
}