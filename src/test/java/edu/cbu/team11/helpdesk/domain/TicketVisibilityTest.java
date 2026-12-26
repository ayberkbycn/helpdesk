package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/** US-02 criterion 2 / SR-14 / NFR-02: a requester cannot open another requester's ticket. */
class TicketVisibilityTest {

    @Test
    void otherRequesterCannotOpenTicket() {
        Ticket ticket = TicketFixtures.newTicket();
        User otherRequester = new User("Other requester", Role.REQUESTER);

        assertThrows(UnauthorizedActionException.class, () -> ticket.requireVisibleTo(otherRequester));
    }
}
