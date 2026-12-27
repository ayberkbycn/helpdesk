package edu.cbu.team11.helpdesk.domain;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 2026-12-21 is a Monday, 2026-12-25 a Friday. Times are written in Europe/Istanbul local time.
 */
class WorkingHoursTest {

    private static Instant at(String localDateTime) {
        return LocalDateTime.parse(localDateTime).atZone(ZoneId.of("Europe/Istanbul")).toInstant();
    }

    @Test
    void timeIsAddedWithinTheSameWorkingDay() {
        assertEquals(at("2026-12-21T11:00"),
                WorkingHours.add(at("2026-12-21T10:00"), Duration.ofHours(1)));
    }

    @Test
    void timeLeftAfterTheEndOfTheDayContinuesOnTheNextMorning() {
        assertEquals(at("2026-12-22T09:00"),
                WorkingHours.add(at("2026-12-21T17:00"), Duration.ofHours(1)));
    }

    @Test
    void weekendIsSkipped() {
        // US-11 criterion 3: Friday 17:00 plus one working hour is Monday 09:00.
        assertEquals(at("2026-12-28T09:00"),
                WorkingHours.add(at("2026-12-25T17:00"), Duration.ofHours(1)));
    }

    @Test
    void countingStartsAtOpeningTimeWhenTheStartIsBeforeWorkingHours() {
        assertEquals(at("2026-12-21T09:30"),
                WorkingHours.add(at("2026-12-21T07:00"), Duration.ofHours(1)));
    }

    @Test
    void countingStartsOnTheNextMorningWhenTheStartIsAfterWorkingHours() {
        assertEquals(at("2026-12-22T09:30"),
                WorkingHours.add(at("2026-12-21T20:00"), Duration.ofHours(1)));
    }

    @Test
    void countingStartsOnMondayWhenTheStartIsAtTheWeekend() {
        assertEquals(at("2026-12-28T09:30"),
                WorkingHours.add(at("2026-12-26T12:00"), Duration.ofHours(1)));
    }

    @Test
    void fullWorkingDayEndsAtClosingTimeOfTheSameDay() {
        assertEquals(at("2026-12-21T17:30"),
                WorkingHours.add(at("2026-12-21T08:30"), Duration.ofHours(9)));
    }

    @Test
    void closingTimeItselfIsOutsideWorkingHours() {
        assertEquals(at("2026-12-22T09:30"),
                WorkingHours.add(at("2026-12-21T17:30"), Duration.ofHours(1)));
    }

    @Test
    void threeWorkingDaysEndAtTheSameTimeThreeWorkingDaysLater() {
        assertEquals(at("2026-12-24T10:00"),
                WorkingHours.add(at("2026-12-21T10:00"), Duration.ofHours(27)));
    }

    @Test
    void fiveWorkingDaysAcrossAWeekendEndOneWeekLater() {
        assertEquals(at("2026-12-31T10:00"),
                WorkingHours.add(at("2026-12-24T10:00"), Duration.ofHours(45)));
    }
}
