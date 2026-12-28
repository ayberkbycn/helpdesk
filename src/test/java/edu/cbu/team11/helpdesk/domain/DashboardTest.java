package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardTest {

    private final User manager = new User("Manager", Role.MANAGER);
    private final User tech1 = new User("tech1", Role.TECHNICIAN);
    private final User tech2 = new User("tech2", Role.TECHNICIAN);
    private final Clock now = TicketFixtures.clockAt("2026-12-21T12:01");

    private Ticket assignedTo(User technician) {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager);
        return ticket;
    }

    private Ticket inProgressWith(User technician) {
        Ticket ticket = assignedTo(technician);
        ticket.startWork(technician);
        return ticket;
    }

    private Ticket resolvedBy(User technician) {
        Ticket ticket = inProgressWith(technician);
        ticket.resolve("Fixed", technician, TicketFixtures.CLOCK);
        return ticket;
    }

    // US-12 criterion 1: open tickets (Assigned, In Progress, Reopened) per technician.
    @Test
    void countsOpenTicketsPerTechnician() {
        Ticket reopened = resolvedBy(tech1);
        reopened.reopen(TicketFixtures.REQUESTER);
        List<Ticket> tickets = List.of(
                assignedTo(tech1), inProgressWith(tech1), reopened,
                assignedTo(tech2),
                resolvedBy(tech2), TicketFixtures.newTicket());

        Dashboard dashboard = Dashboard.of(tickets, now);

        assertEquals(Map.of("tech1", 3L, "tech2", 1L), dashboard.openTicketsPerTechnician());
    }
}
