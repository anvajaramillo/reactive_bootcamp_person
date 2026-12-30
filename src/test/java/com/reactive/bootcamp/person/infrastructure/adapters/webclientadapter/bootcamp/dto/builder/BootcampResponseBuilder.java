package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp.dto.builder;

import com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp.dto.BootcampResponse;

import java.time.LocalDate;

public class BootcampResponseBuilder {

    private Long id = 1L;
    private LocalDate launchDate = LocalDate.of(2027, 2, 1);
    private Integer durationDays = 10;

    public static BootcampResponseBuilder aBootcampResponse() {
        return new BootcampResponseBuilder();
    }

    public BootcampResponseBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public BootcampResponseBuilder withLaunchDate(LocalDate launchDate) {
        this.launchDate = launchDate;
        return this;
    }

    public BootcampResponseBuilder withDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
        return this;
    }

    public BootcampResponse build() {
        return new BootcampResponse(id, launchDate, durationDays);
    }
}