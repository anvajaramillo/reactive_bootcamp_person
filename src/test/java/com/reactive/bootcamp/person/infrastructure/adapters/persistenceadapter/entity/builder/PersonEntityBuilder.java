package com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.builder;

import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.PersonEntity;

public class PersonEntityBuilder {

    private Long id = 1L;
    private String name = "Ana";
    private String email = "ana@mail.com";
    private Integer age = 30;

    public static PersonEntityBuilder aPersonEntity() {
        return new PersonEntityBuilder();
    }

    public PersonEntityBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public PersonEntityBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public PersonEntityBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public PersonEntityBuilder withAge(Integer age) {
        this.age = age;
        return this;
    }

    public PersonEntity build() {
        return new PersonEntity(id, name, email, age);
    }
}