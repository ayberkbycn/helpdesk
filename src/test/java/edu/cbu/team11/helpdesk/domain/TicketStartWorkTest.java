package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketStartWorkTest {

    private final User manager = new User("Manager", Role.MANAGER);
    private final User technician = new User("Tech", Role.TECHNICIAN);

    private Ticket assignedTicket() {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);
        return ticket;
    }

    @Test
    void assignedTechnicianStartsWork() {
        Ticket ticket = assignedTicket();

        ticket.startWork(technician, TicketFixtures.CLOCK);

        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
    }

    @Test
    void otherTechnicianCannotStartWork() {
        Ticket ticket = assignedTicket();
        User otherTechnician = new User("Other Tech", Role.TECHNICIAN);

        assertThrows(UnauthorizedActionException.class,
                () -> ticket.startWork(otherTechnician, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
    }

    @Test
    void managerCannotStartWork() {
        Ticket ticket = assignedTicket();

        assertThrows(UnauthorizedActionException.class,
                () -> ticket.startWork(manager, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
    }

    @Test
    void workCannotBeStartedOnNewTicket() {
        Ticket ticket = TicketFixtures.newTicket();

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.startWork(technician, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
    }

    @Test
    void workCannotBeStartedTwice() {
        Ticket ticket = assignedTicket();
        ticket.startWork(technician, TicketFixtures.CLOCK);

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.startWork(technician, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
    }
}
