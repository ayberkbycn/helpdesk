package edu.cbu.team11.helpdesk.domain;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Allowed times of FS-2. One working day is 9 working hours (SRS assumption A2). */
class PriorityTest {

    @Test
    void highAllowsOneWorkingHourToRespondAndOneWorkingDayToResolve() {
        assertEquals(Duration.ofHours(1), Priority.HIGH.responseTime());
        assertEquals(Duration.ofHours(9), Priority.HIGH.resolutionTime());
    }

    @Test
    void mediumAllowsFourWorkingHoursToRespondAndThreeWorkingDaysToResolve() {
        assertEquals(Duration.ofHours(4), Priority.MEDIUM.responseTime());
        assertEquals(Duration.ofHours(27), Priority.MEDIUM.resolutionTime());
    }

    @Test
    void lowAllowsOneWorkingDayToRespondAndFiveWorkingDaysToResolve() {
        assertEquals(Duration.ofHours(9), Priority.LOW.responseTime());
        assertEquals(Duration.ofHours(45), Priority.LOW.resolutionTime());
    }

    @Test
    void eachPriorityHasItsEscalationDelay() {
        // SR-17 (CHG-01): working time an overdue ticket may stay overdue before it is escalated.
        assertEquals(Duration.ofHours(1), Priority.HIGH.escalationDelay());
        assertEquals(Duration.ofHours(4), Priority.MEDIUM.escalationDelay());
        assertEquals(Duration.ofHours(9), Priority.LOW.escalationDelay());
    }
}
