package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import java.time.Clock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketAutoCloseTest {

    private final User manager = new User("Manager", Role.MANAGER);
    private final User technician = new User("Tech", Role.TECHNICIAN);

    /** A ticket resolved on Monday 2026-12-14 at 10:00 (Istanbul time). */
    private Ticket resolvedTicket() {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager);
        ticket.startWork(technician);
        ticket.resolve("Replaced the cable", technician, TicketFixtures.clockAt("2026-12-14T10:00"));
        return ticket;
    }

    // US-10 criterion 1: resolved 7 calendar days ago, no requester action
    @Test
    void resolvedTicketIsClosedSevenDaysAfterItsResolution() {
        Ticket ticket = resolvedTicket();
        Clock sevenDaysLater = TicketFixtures.clockAt("2026-12-21T10:00");

        boolean closed = ticket.autoClose(sevenDaysLater);

        assertTrue(closed);
        assertEquals(TicketStatus.CLOSED, ticket.getStatus());
        assertEquals(sevenDaysLater.instant(), ticket.getClosedAt());
    }
}
