package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** US-03 / SR-10: a requester cancels their own ticket while it is still New (DT-1 row 2). */
class TicketCancelTest {

    @Test
    void ownerCancelsNewTicket() {
        Ticket ticket = TicketFixtures.newTicket();

        ticket.cancel(TicketFixtures.REQUESTER, TicketFixtures.CLOCK);

        assertEquals(TicketStatus.CANCELLED, ticket.getStatus());
    }

    @Test
    void assignedTicketCannotBeCancelled() {
        User manager = new User("Manager", Role.MANAGER);
        User technician = new User("Tech", Role.TECHNICIAN);
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);

        InvalidStatusTransitionException exception = assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.cancel(TicketFixtures.REQUESTER, TicketFixtures.CLOCK));

        assertEquals("Cannot change status from ASSIGNED to CANCELLED", exception.getMessage());
        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
    }

    @Test
    void otherRequesterCannotCancel() {
        Ticket ticket = TicketFixtures.newTicket();
        User otherRequester = new User("Other requester", Role.REQUESTER);

        assertThrows(UnauthorizedActionException.class, () -> ticket.cancel(otherRequester, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
    }
}
