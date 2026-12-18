package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketStartWorkTest {

    private final User manager = new User("Manager", Role.MANAGER);
    private final User technician = new User("Tech", Role.TECHNICIAN);

    private Ticket assignedTicket() {
        Ticket ticket = Ticket.create("Projector broken", Category.HARDWARE,
                "Projector does not turn on", "Building B, Room 204");
        ticket.assign(technician, manager);
        return ticket;
    }

    @Test
    void assignedTechnicianStartsWork() {
        Ticket ticket = assignedTicket();

        ticket.startWork(technician);

        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
    }

    @Test
    void otherTechnicianCannotStartWork() {
        Ticket ticket = assignedTicket();
        User otherTechnician = new User("Other Tech", Role.TECHNICIAN);

        assertThrows(UnauthorizedActionException.class,
                () -> ticket.startWork(otherTechnician));
        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
    }

    @Test
    void managerCannotStartWork() {
        Ticket ticket = assignedTicket();

        assertThrows(UnauthorizedActionException.class,
                () -> ticket.startWork(manager));
        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
    }

    @Test
    void workCannotBeStartedOnNewTicket() {
        Ticket ticket = Ticket.create("Projector broken", Category.HARDWARE,
                "Projector does not turn on", "Building B, Room 204");

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.startWork(technician));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
    }

    @Test
    void workCannotBeStartedTwice() {
        Ticket ticket = assignedTicket();
        ticket.startWork(technician);

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.startWork(technician));
        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
    }
}
