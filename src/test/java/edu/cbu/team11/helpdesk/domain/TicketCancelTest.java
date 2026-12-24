package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** US-03 / SR-10: a requester cancels their own ticket while it is still New (DT-1 row 2). */
class TicketCancelTest {

    @Test
    void ownerCancelsNewTicket() {
        Ticket ticket = TicketFixtures.newTicket();

        ticket.cancel(TicketFixtures.REQUESTER);

        assertEquals(TicketStatus.CANCELLED, ticket.getStatus());
    }
}
