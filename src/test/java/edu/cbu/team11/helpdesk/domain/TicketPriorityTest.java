package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketPriorityTest {

    private Ticket validTicket() {
        return Ticket.create("Projector broken", Category.HARDWARE,
                "Projector does not turn on", "Building B, Room 204");
    }

    @Test
    void nonManagerCannotSetPriority() {
        Ticket ticket = validTicket();
        User technician = new User("Tech", Role.TECHNICIAN);

        assertThrows(UnauthorizedActionException.class,
                () -> ticket.setPriority(Priority.HIGH, technician));
        assertNull(ticket.getPriority());
    }

    @Test
    void managerCanSetPriority() {
        Ticket ticket = validTicket();
        User manager = new User("Manager", Role.MANAGER);

        ticket.setPriority(Priority.HIGH, manager);

        assertEquals(Priority.HIGH, ticket.getPriority());
    }
}
