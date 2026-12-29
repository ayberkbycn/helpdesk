package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DashboardTest {

    private final User manager = new User("Manager", Role.MANAGER);
    private final User tech1 = new User("tech1", Role.TECHNICIAN);
    private final User tech2 = new User("tech2", Role.TECHNICIAN);
    private final Clock now = TicketFixtures.clockAt("2026-12-21T12:01");

    private Ticket assignedTo(User technician) {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);
        return ticket;
    }

    private Ticket inProgressWith(User technician) {
        Ticket ticket = assignedTo(technician);
        ticket.startWork(technician, TicketFixtures.CLOCK);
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
        reopened.reopen(TicketFixtures.REQUESTER, TicketFixtures.CLOCK);
        List<Ticket> tickets = List.of(
                assignedTo(tech1), inProgressWith(tech1), reopened,
                assignedTo(tech2),
                resolvedBy(tech2), TicketFixtures.newTicket());

        Dashboard dashboard = Dashboard.of(tickets, now);

        assertEquals(Map.of("tech1", 3L, "tech2", 1L), dashboard.openTicketsPerTechnician());
    }

    private Ticket withHighPriorityAt(String localTime) {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.setPriority(Priority.HIGH, manager, TicketFixtures.clockAt(localTime));
        return ticket;
    }

    private Ticket closedAt(String localTime) {
        Ticket ticket = resolvedBy(tech1);
        ticket.confirm(TicketFixtures.REQUESTER, TicketFixtures.clockAt(localTime));
        return ticket;
    }

    // US-12 criterion 2 and CHG-01: overdue and escalated tickets are counted at the time of the request.
    @Test
    void countsOverdueAndEscalatedTickets() {
        List<Ticket> tickets = List.of(
                withHighPriorityAt("2026-12-21T10:00"),   // response deadline 11:00, escalated after 12:00
                withHighPriorityAt("2026-12-21T10:30"),   // response deadline 11:30, escalated after 12:30
                withHighPriorityAt("2026-12-21T11:30"),   // response deadline 12:30, not overdue yet
                TicketFixtures.newTicket());              // no priority, never overdue

        Dashboard dashboard = Dashboard.of(tickets, now);

        assertEquals(2, dashboard.overdueTickets());
        assertEquals(1, dashboard.escalatedTickets());
    }

    // US-12 criterion 2: closed in the last 7 days; a ticket closed exactly 7 days ago is no longer counted.
    @Test
    void countsTicketsClosedInTheLast7Days() {
        List<Ticket> tickets = List.of(
                closedAt("2026-12-21T09:00"),
                closedAt("2026-12-14T12:02"),
                closedAt("2026-12-14T12:01"),
                resolvedBy(tech1));

        Dashboard dashboard = Dashboard.of(tickets, now);

        assertEquals(2, dashboard.closedInLast7Days());
    }

    // US-12 criterion 3: only the manager can open the dashboard.
    @Test
    void technicianAndRequesterCannotOpenTheDashboard() {
        assertThrows(UnauthorizedActionException.class, () -> Dashboard.of(tech1, List.of(), now));
        assertThrows(UnauthorizedActionException.class, () -> Dashboard.of(TicketFixtures.REQUESTER, List.of(), now));
        assertThrows(UnauthorizedActionException.class, () -> Dashboard.of(null, List.of(), now));
    }

    @Test
    void managerOpensTheDashboard() {
        Dashboard dashboard = Dashboard.of(manager, List.of(assignedTo(tech2)), now);

        assertEquals(Map.of("tech2", 1L), dashboard.openTicketsPerTechnician());
    }
}
