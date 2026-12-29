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

    @Test
    void newTicketIsNotOverdueAtTheResponseDeadline() {
        // Assumption A5: at the deadline instant the ticket is not overdue yet.
        assertFalse(overdueAt(newTicketWithHighPriority(), "2026-12-21T11:00"));
    }

    @Test
    void newTicketIsNotOverdueOneMinuteBeforeTheResponseDeadline() {
        assertFalse(overdueAt(newTicketWithHighPriority(), "2026-12-21T10:59"));
    }

    @Test
    void ticketWithoutPriorityIsNeverOverdue() {
        assertFalse(overdueAt(TicketFixtures.newTicket(), "2027-06-01T10:00"));
    }

    @Test
    void ticketThatLeftNewIsNotOverdueAfterTheResponseDeadline() {
        Ticket ticket = newTicketWithHighPriority();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);

        assertFalse(overdueAt(ticket, "2026-12-21T11:01"));
    }

    @Test
    void assignedTicketIsOverdueOneMinuteAfterTheResolutionDeadline() {
        Ticket ticket = newTicketWithHighPriority();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);

        assertTrue(overdueAt(ticket, "2026-12-22T10:01"));
    }

    @Test
    void resolvedTicketIsNotOverdueAfterTheResolutionDeadline() {
        Ticket ticket = newTicketWithHighPriority();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);
        ticket.startWork(technician, TicketFixtures.CLOCK);
        ticket.resolve("Replaced the projector lamp", technician, TicketFixtures.clockAt("2026-12-21T15:00"));

        assertFalse(overdueAt(ticket, "2026-12-22T10:01"));
    }

    @Test
    void assignedTicketIsNotOverdueAtTheResolutionDeadline() {
        Ticket ticket = newTicketWithHighPriority();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);

        assertFalse(overdueAt(ticket, "2026-12-22T10:00"));
    }

    @Test
    void ticketInProgressIsOverdueAfterTheResolutionDeadline() {
        Ticket ticket = newTicketWithHighPriority();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);
        ticket.startWork(technician, TicketFixtures.CLOCK);

        assertTrue(overdueAt(ticket, "2026-12-22T10:01"));
    }

    @Test
    void reopenedTicketIsOverdueAfterTheResolutionDeadline() {
        Ticket ticket = newTicketWithHighPriority();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);
        ticket.startWork(technician, TicketFixtures.CLOCK);
        ticket.resolve("Replaced the projector lamp", technician, TicketFixtures.clockAt("2026-12-21T15:00"));
        ticket.reopen(TicketFixtures.REQUESTER, TicketFixtures.CLOCK);

        assertTrue(overdueAt(ticket, "2026-12-22T10:01"));
    }

    @Test
    void closedTicketIsNotOverdue() {
        Ticket ticket = newTicketWithHighPriority();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);
        ticket.startWork(technician, TicketFixtures.CLOCK);
        ticket.resolve("Replaced the projector lamp", technician, TicketFixtures.clockAt("2026-12-21T15:00"));
        ticket.confirm(TicketFixtures.REQUESTER, TicketFixtures.CLOCK);

        assertFalse(overdueAt(ticket, "2026-12-22T10:01"));
    }

    @Test
    void cancelledTicketIsNotOverdue() {
        Ticket ticket = newTicketWithHighPriority();
        ticket.cancel(TicketFixtures.REQUESTER, TicketFixtures.CLOCK);

        assertFalse(overdueAt(ticket, "2026-12-22T10:01"));
    }
}
