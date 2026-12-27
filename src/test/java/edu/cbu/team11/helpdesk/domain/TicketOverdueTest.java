package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Overdue flag (SR-12, US-11 criterion 4, assumption A5). Every ticket here gets priority High on
 * Monday 2026-12-21 at 10:00: the response deadline is Monday 11:00, the resolution deadline Tuesday 10:00.
 * Times are written in Europe/Istanbul local time.
 */
class TicketOverdueTest {

    private final User manager = new User("Manager", Role.MANAGER);
    private final User technician = new User("Tech", Role.TECHNICIAN);

    private Ticket newTicketWithHighPriority() {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.setPriority(Priority.HIGH, manager, TicketFixtures.clockAt("2026-12-21T10:00"));
        return ticket;
    }

    private static boolean overdueAt(Ticket ticket, String localDateTime) {
        return ticket.isOverdue(TicketFixtures.clockAt(localDateTime));
    }

    @Test
    void newTicketIsOverdueOneMinuteAfterTheResponseDeadline() {
        assertTrue(overdueAt(newTicketWithHighPriority(), "2026-12-21T11:01"));
    }
}
