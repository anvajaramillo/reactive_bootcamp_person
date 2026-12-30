package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp.dto;

import java.time.LocalDate;

public record BootcampResponse(Long id, LocalDate launchDate, Integer durationDays) {
}