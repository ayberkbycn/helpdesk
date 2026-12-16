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
}