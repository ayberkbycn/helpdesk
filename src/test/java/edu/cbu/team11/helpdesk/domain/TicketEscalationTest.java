package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Escalation (SR-17, change CHG-01, US-11 criteria 6 to 8): an overdue ticket is escalated when it has stayed
 * overdue for longer than the escalation delay of its priority, counted in working hours.
 * 2026-12-21 is a Monday, 2026-12-25 a Friday. Times are written in Europe/Istanbul local time.
 */
class TicketEscalationTest {

    private final User manager = new User("Manager", Role.MANAGER);
    private final User technician = new User("Tech", Role.TECHNICIAN);

    private Ticket newTicket(Priority priority, String prioritySetAt) {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.setPriority(priority, manager, TicketFixtures.clockAt(prioritySetAt));
        return ticket;
    }

    /** High on Monday 10:00: response deadline Monday 11:00, resolution deadline Tuesday 10:00. */
    private Ticket newHighTicket() {
        return newTicket(Priority.HIGH, "2026-12-21T10:00");
    }

    private Ticket assignedHighTicket() {
        Ticket ticket = newHighTicket();
        ticket.assign(technician, manager);
        return ticket;
    }

    private static boolean escalatedAt(Ticket ticket, String localDateTime) {
        return ticket.isEscalated(TicketFixtures.clockAt(localDateTime));
    }

    @Test
    void newHighTicketIsEscalatedOneMinuteAfterOneWorkingHourOverdue() {
        assertTrue(escalatedAt(newHighTicket(), "2026-12-21T12:01"));
    }

    @Test
    void newHighTicketIsNotEscalatedAtItsEscalationTime() {
        assertFalse(escalatedAt(newHighTicket(), "2026-12-21T12:00"));
    }

    @Test
    void overdueTicketIsNotEscalatedBeforeTheDelayHasPassed() {
        assertFalse(escalatedAt(newHighTicket(), "2026-12-21T11:01"));
    }

    @Test
    void ticketWithoutPriorityIsNeverEscalated() {
        assertFalse(escalatedAt(TicketFixtures.newTicket(), "2027-06-01T10:00"));
    }

    @Test
    void ticketThatLeftNewIsNotEscalatedByTheResponseDeadline() {
        assertFalse(escalatedAt(assignedHighTicket(), "2026-12-21T12:01"));
    }

    @Test
    void assignedHighTicketIsEscalatedOneMinuteAfterOneWorkingHourPastTheResolutionDeadline() {
        assertTrue(escalatedAt(assignedHighTicket(), "2026-12-22T11:01"));
    }
}
