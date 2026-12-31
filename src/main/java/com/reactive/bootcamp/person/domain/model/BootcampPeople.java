package com.reactive.bootcamp.person.domain.model;

import java.util.List;

public record BootcampPeople(Long bootcampId, List<Person> people) {
}