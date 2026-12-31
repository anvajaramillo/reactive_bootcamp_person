package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.dto;

import java.util.List;

public record BootcampPeopleRequest(Long bootcampId, List<PersonReportRequest> people) {
}