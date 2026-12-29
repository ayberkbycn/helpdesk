package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import java.time.Clock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketAutoCloseTest {

    private final User manager = new User("Manager", Role.MANAGER);
    private final User technician = new User("Tech", Role.TECHNICIAN);

    /** A ticket resolved on Monday 2026-12-14 at 10:00 (Istanbul time). */
    private Ticket resolvedTicket() {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);
        ticket.startWork(technician, TicketFixtures.CLOCK);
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

    // US-10 criterion 2: 6 days and 23 hours after the resolution the ticket stays Resolved
    @Test
    void resolvedTicketStaysResolvedSixDaysAndTwentyThreeHoursAfterItsResolution() {
        Ticket ticket = resolvedTicket();

        boolean closed = ticket.autoClose(TicketFixtures.clockAt("2026-12-21T09:00"));

        assertFalse(closed);
        assertEquals(TicketStatus.RESOLVED, ticket.getStatus());
        assertNull(ticket.getClosedAt());
    }

    @Test
    void reopenedTicketIsNotClosedAutomatically() {
        Ticket ticket = resolvedTicket();
        ticket.reopen(TicketFixtures.REQUESTER, TicketFixtures.CLOCK);

        boolean closed = ticket.autoClose(TicketFixtures.clockAt("2026-12-22T10:00"));

        assertFalse(closed);
        assertEquals(TicketStatus.REOPENED, ticket.getStatus());
    }

    @Test
    void newTicketIsNotClosedAutomatically() {
        Ticket ticket = TicketFixtures.newTicket();

        assertFalse(ticket.autoClose(TicketFixtures.clockAt("2026-12-31T10:00")));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
    }

    @Test
    void confirmedTicketKeepsItsClosingTime() {
        Ticket ticket = resolvedTicket();
        Clock confirmClock = TicketFixtures.clockAt("2026-12-15T10:00");
        ticket.confirm(TicketFixtures.REQUESTER, confirmClock);

        assertFalse(ticket.autoClose(TicketFixtures.clockAt("2026-12-22T10:00")));
        assertEquals(confirmClock.instant(), ticket.getClosedAt());
    }
}
