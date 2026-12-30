package com.reactive.bootcamp.person.domain.model;

public record Person(Long id, String name, String email, Integer age) {

    public static Person aPerson(Person person, String email) {
        return new Person(
                person.id(),
                person.name(),
                email,
                person.age());
    }
}