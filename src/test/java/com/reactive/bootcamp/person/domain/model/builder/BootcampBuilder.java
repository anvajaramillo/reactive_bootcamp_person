package com.reactive.bootcamp.person.domain.model.builder;

import com.reactive.bootcamp.person.domain.model.Bootcamp;

import java.time.LocalDate;

public class BootcampBuilder {

    private Long id = 1L;
    private LocalDate launchDate = LocalDate.of(2027, 2, 1);
    private Integer durationDays = 10;

    public static BootcampBuilder aBootcamp() {
        return new BootcampBuilder();
    }

    public BootcampBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public BootcampBuilder withLaunchDate(LocalDate launchDate) {
        this.launchDate = launchDate;
        return this;
    }

    public BootcampBuilder withDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
        return this;
    }

    public Bootcamp build() {
        return new Bootcamp(id, launchDate, durationDays);
    }
}