package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** HD-17 / SR-16 (US-14): every status change is recorded with old status, new status, user and time. */
class TicketHistoryTest {

    private final User manager = new User("Manager", Role.MANAGER);
    private final User technician = new User("Tech", Role.TECHNICIAN);

    // US-14 criterion 1
    @Test
    void creationAndAssignmentAreRecorded() {
        Ticket ticket = TicketFixtures.newTicket();
        Clock assignClock = TicketFixtures.clockAt("2026-12-21T10:00");

        ticket.assign(technician, manager, assignClock);

        assertEquals(List.of(
                new StatusChange(null, TicketStatus.NEW, "Requester", TicketFixtures.CLOCK.instant()),
                new StatusChange(TicketStatus.NEW, TicketStatus.ASSIGNED, "Manager", assignClock.instant())),
                ticket.getHistory());
    }
}
