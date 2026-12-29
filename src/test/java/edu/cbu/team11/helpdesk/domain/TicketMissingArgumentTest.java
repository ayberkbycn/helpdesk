package edu.cbu.team11.helpdesk.domain;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Missing arguments (HD-22). The API always names the acting user, but the rules must not depend on that:
 * a call without an acting user is rejected like any other unauthorized call and leaves the ticket unchanged.
 */
class TicketMissingArgumentTest {

    private final User manager = new User("Manager", Role.MANAGER);
    private final User technician = new User("Tech", Role.TECHNICIAN);

    private Ticket assignedTicket() {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);
        return ticket;
    }

    private Ticket ticketInProgress() {
        Ticket ticket = assignedTicket();
        ticket.startWork(technician, TicketFixtures.CLOCK);
        return ticket;
    }

    private Ticket resolvedTicket() {
        Ticket ticket = ticketInProgress();
        ticket.resolve("Replaced the projector lamp", technician, TicketFixtures.CLOCK);
        return ticket;
    }

    @Test
    void priorityCannotBeSetWithoutAnActingUser() {
        Ticket ticket = TicketFixtures.newTicket();

        assertThrows(UnauthorizedActionException.class,
                () -> ticket.setPriority(Priority.HIGH, null, TicketFixtures.CLOCK));
        assertNull(ticket.getPriority());
    }

    @Test
    void ticketCannotBeAssignedWithoutAnActingUser() {
        Ticket ticket = TicketFixtures.newTicket();

        assertThrows(UnauthorizedActionException.class, () -> ticket.assign(technician, null, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
        assertNull(ticket.getAssignee());
    }

    @Test
    void workCannotBeStartedWithoutAnActingUser() {
        Ticket ticket = assignedTicket();

        assertThrows(UnauthorizedActionException.class, () -> ticket.startWork(null, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
    }

    @Test
    void ticketCannotBeResolvedWithoutAnActingUser() {
        Ticket ticket = ticketInProgress();

        assertThrows(UnauthorizedActionException.class,
                () -> ticket.resolve("Replaced the projector lamp", null, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
        assertNull(ticket.getResolutionNote());
    }

    @Test
    void resolutionCannotBeConfirmedWithoutAnActingUser() {
        Ticket ticket = resolvedTicket();

        assertThrows(UnauthorizedActionException.class, () -> ticket.confirm(null, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.RESOLVED, ticket.getStatus());
    }

    @Test
    void ticketCannotBeReopenedWithoutAnActingUser() {
        Ticket ticket = resolvedTicket();

        assertThrows(UnauthorizedActionException.class, () -> ticket.reopen(null, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.RESOLVED, ticket.getStatus());
        assertEquals(0, ticket.getReopenCount());
    }

    @Test
    void ticketCannotBeCancelledWithoutAnActingUser() {
        Ticket ticket = TicketFixtures.newTicket();

        assertThrows(UnauthorizedActionException.class, () -> ticket.cancel(null, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
    }

    @Test
    void ticketCannotBeOpenedWithoutAViewer() {
        Ticket ticket = TicketFixtures.newTicket();

        assertThrows(UnauthorizedActionException.class, () -> ticket.requireVisibleTo(null));
    }

    @Test
    void priorityCannotBeEmpty() {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.setPriority(Priority.LOW, manager, TicketFixtures.clockAt("2026-12-21T10:00"));

        MissingFieldsException exception = assertThrows(MissingFieldsException.class,
                () -> ticket.setPriority(null, manager, TicketFixtures.clockAt("2026-12-23T15:00")));

        // Low on Monday 10:00: the response deadline stays Tuesday 10:00.
        assertEquals(List.of("priority"), exception.getMissingFields());
        assertEquals(Priority.LOW, ticket.getPriority());
        assertEquals(TicketFixtures.clockAt("2026-12-22T10:00").instant(), ticket.getResponseDeadline());
    }

    @Test
    void ticketCannotBeAssignedToNobody() {
        Ticket ticket = TicketFixtures.newTicket();

        assertThrows(InvalidAssigneeException.class, () -> ticket.assign(null, manager, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
        assertNull(ticket.getAssignee());
    }

    @Test
    void requesterCannotSetPriority() {
        Ticket ticket = TicketFixtures.newTicket();

        assertThrows(UnauthorizedActionException.class,
                () -> ticket.setPriority(Priority.HIGH, TicketFixtures.REQUESTER, TicketFixtures.CLOCK));
        assertNull(ticket.getPriority());
    }
}
