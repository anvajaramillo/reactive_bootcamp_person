package com.reactive.bootcamp.person.domain.model;

import java.time.LocalDate;

public record Bootcamp(Long id, LocalDate launchDate, Integer durationDays) {

    public LocalDate endDate() {
        return launchDate.plusDays(durationDays - 1L);
    }

    public boolean overlapsWith(Bootcamp other) {
        return !launchDate.isAfter(other.endDate()) && !other.launchDate().isAfter(endDate());
    }
}