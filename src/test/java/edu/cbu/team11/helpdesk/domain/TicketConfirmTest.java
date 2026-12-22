package edu.cbu.team11.helpdesk.domain;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TicketConfirmTest {

    private final User manager = new User("Manager", Role.MANAGER);
    private final User technician = new User("Tech", Role.TECHNICIAN);
    private final Clock resolveClock = Clock.fixed(Instant.parse("2026-12-18T11:30:00Z"), ZoneOffset.UTC);

    private Ticket ticketInProgress() {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager);
        ticket.startWork(technician);
        return ticket;
    }

    private Ticket resolvedTicket() {
        Ticket ticket = ticketInProgress();
        ticket.resolve("Replaced the projector lamp", technician, resolveClock);
        return ticket;
    }

    @Test
    void ownerConfirmsResolvedTicket() {
        Ticket ticket = resolvedTicket();

        ticket.confirm(TicketFixtures.REQUESTER);

        assertEquals(TicketStatus.CLOSED, ticket.getStatus());
    }
}
