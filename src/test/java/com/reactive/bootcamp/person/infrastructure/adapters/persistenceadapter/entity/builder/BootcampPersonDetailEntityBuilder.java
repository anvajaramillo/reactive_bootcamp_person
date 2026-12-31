package com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.builder;

import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.BootcampPersonDetailEntity;

public class BootcampPersonDetailEntityBuilder {

    private Long bootcampId = 1L;
    private Long personId = 1L;
    private String name = "Ana";
    private String email = "ana@mail.com";
    private Integer age = 30;

    public static BootcampPersonDetailEntityBuilder aBootcampPersonDetailEntity() {
        return new BootcampPersonDetailEntityBuilder();
    }

    public BootcampPersonDetailEntityBuilder withBootcampId(Long bootcampId) {
        this.bootcampId = bootcampId;
        return this;
    }

    public BootcampPersonDetailEntityBuilder withPersonId(Long personId) {
        this.personId = personId;
        return this;
    }

    public BootcampPersonDetailEntityBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public BootcampPersonDetailEntityBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public BootcampPersonDetailEntityBuilder withAge(Integer age) {
        this.age = age;
        return this;
    }

    public BootcampPersonDetailEntity build() {
        return new BootcampPersonDetailEntity(bootcampId, personId, name, email, age);
    }
}