package com.reactive.bootcamp.person.domain.model;

import java.util.Set;

public record PersonBootcamps(Person person, Set<Long> bootcampIds) {

    public static PersonBootcamps aPersonBootcamps(PersonBootcamps personBootcamps, Person person) {
        return new PersonBootcamps(
                person,
                personBootcamps.bootcampIds());
    }
}