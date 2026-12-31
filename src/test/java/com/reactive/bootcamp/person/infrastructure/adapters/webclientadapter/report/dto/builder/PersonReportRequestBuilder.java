package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.dto.builder;

import com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.dto.PersonReportRequest;

public class PersonReportRequestBuilder {

    private Long id = 1L;
    private String name = "Ana";
    private String email = "ana@mail.com";

    public static PersonReportRequestBuilder aPersonReportRequest() {
        return new PersonReportRequestBuilder();
    }

    public PersonReportRequestBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public PersonReportRequestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public PersonReportRequestBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public PersonReportRequest build() {
        return new PersonReportRequest(id, name, email);
    }
}