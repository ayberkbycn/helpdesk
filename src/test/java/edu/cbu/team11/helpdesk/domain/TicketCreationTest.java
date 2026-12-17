package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketCreationTest {

    @Test
    void ticketWithoutTitleIsRejected() {
        assertThrows(MissingFieldsException.class,
                () -> Ticket.create("", Category.HARDWARE,
                        "Projector does not turn on", "Building B, Room 204"));
    }
}