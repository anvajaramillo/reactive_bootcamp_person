package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.dto.builder;

import com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.dto.BootcampPeopleRequest;
import com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.dto.PersonReportRequest;

import java.util.List;

import static com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.dto.builder.PersonReportRequestBuilder.aPersonReportRequest;

public class BootcampPeopleRequestBuilder {

    private Long bootcampId = 1L;
    private List<PersonReportRequest> people = List.of(aPersonReportRequest().build());

    public static BootcampPeopleRequestBuilder aBootcampPeopleRequest() {
        return new BootcampPeopleRequestBuilder();
    }

    public BootcampPeopleRequestBuilder withBootcampId(Long bootcampId) {
        this.bootcampId = bootcampId;
        return this;
    }

    public BootcampPeopleRequestBuilder withPeople(List<PersonReportRequest> people) {
        this.people = people;
        return this;
    }

    public BootcampPeopleRequest build() {
        return new BootcampPeopleRequest(bootcampId, people);
    }
}