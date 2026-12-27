package edu.cbu.team11.helpdesk.domain;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Deadlines are calculated when the manager sets the priority (SR-04, FS-2, US-11).
 * 2026-12-21 is a Monday, 2026-12-25 a Friday. Times are written in Europe/Istanbul local time.
 */
class TicketDeadlineTest {

    private final User manager = new User("Manager", Role.MANAGER);

    private static Instant at(String localDateTime) {
        return TicketFixtures.clockAt(localDateTime).instant();
    }

    @Test
    void settingThePriorityStoresTheResponseDeadline() {
        Ticket ticket = TicketFixtures.newTicket();

        ticket.setPriority(Priority.HIGH, manager, TicketFixtures.clockAt("2026-12-21T10:00"));

        assertEquals(at("2026-12-21T11:00"), ticket.getResponseDeadline());
    }

    @Test
    void settingThePriorityStoresTheResolutionDeadline() {
        Ticket ticket = TicketFixtures.newTicket();

        ticket.setPriority(Priority.HIGH, manager, TicketFixtures.clockAt("2026-12-21T10:00"));

        assertEquals(at("2026-12-22T10:00"), ticket.getResolutionDeadline());
    }
}
