package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketStatusTransitionTest {

    @Test
    void newTicketCannotBeClosedDirectly() {
        Ticket ticket = new Ticket();

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.changeStatus(TicketStatus.CLOSED));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
    }

    @Test
    void cancelledTicketCannotChangeStatus() {
        Ticket ticket = new Ticket();
        ticket.changeStatus(TicketStatus.CANCELLED);

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.changeStatus(TicketStatus.ASSIGNED));
        assertEquals(TicketStatus.CANCELLED, ticket.getStatus());
    }

    @Test
    void closedTicketCannotChangeStatus() {
        User manager = new User("Manager", Role.MANAGER);
        User technician = new User("Tech", Role.TECHNICIAN);
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager);
        ticket.startWork(technician);
        ticket.resolve("Replaced the projector lamp", technician, TicketFixtures.CLOCK);
        ticket.changeStatus(TicketStatus.CLOSED);

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.changeStatus(TicketStatus.REOPENED));
        assertEquals(TicketStatus.CLOSED, ticket.getStatus());
    }

    @Test
    void rejectedTransitionNamesCurrentAndRequestedStatus() {
        Ticket ticket = TicketFixtures.newTicket();

        InvalidStatusTransitionException exception = assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.changeStatus(TicketStatus.CLOSED));

        assertEquals("Cannot change status from NEW to CLOSED", exception.getMessage());
    }
}