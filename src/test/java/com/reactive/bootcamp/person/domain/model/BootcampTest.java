package com.reactive.bootcamp.person.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.reactive.bootcamp.person.domain.model.builder.BootcampBuilder.aBootcamp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BootcampTest {

    private static final LocalDate END_DATE = LocalDate.of(2027, 2, 10);
    private static final Bootcamp BOOTCAMP = aBootcamp().build();
    private static final Bootcamp BOOTCAMP_ON_LAST_DAY = aBootcamp().withLaunchDate(END_DATE).build();
    private static final Bootcamp BOOTCAMP_ON_NEXT_DAY = aBootcamp().withLaunchDate(END_DATE.plusDays(1)).build();
    private static final Bootcamp ONE_DAY_BOOTCAMP = aBootcamp().withDurationDays(1).build();

    @Test
    void shouldIncludeLaunchDateWhenCalculatingEndDate() {
        assertEquals(END_DATE, BOOTCAMP.endDate());
    }

    @Test
    void shouldEndOnLaunchDateWhenBootcampLastsOneDay() {
        assertEquals(ONE_DAY_BOOTCAMP.launchDate(), ONE_DAY_BOOTCAMP.endDate());
    }

    @Test
    void shouldOverlapInBothDirectionsWhenBootcampsShareOneDay() {
        assertTrue(BOOTCAMP.overlapsWith(BOOTCAMP_ON_LAST_DAY));
        assertTrue(BOOTCAMP_ON_LAST_DAY.overlapsWith(BOOTCAMP));
    }

    @Test
    void shouldNotOverlapInAnyDirectionWhenBootcampsAreConsecutive() {
        assertFalse(BOOTCAMP.overlapsWith(BOOTCAMP_ON_NEXT_DAY));
        assertFalse(BOOTCAMP_ON_NEXT_DAY.overlapsWith(BOOTCAMP));
    }
}