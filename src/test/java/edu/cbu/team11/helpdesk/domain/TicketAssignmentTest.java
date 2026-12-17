package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketAssignmentTest {

    private final User manager = new User("Manager", Role.MANAGER);
    private final User technician = new User("Tech", Role.TECHNICIAN);

    private Ticket validTicket() {
        return Ticket.create("Projector broken", Category.HARDWARE,
                "Projector does not turn on", "Building B, Room 204");
    }

    @Test
    void managerAssignsNewTicketToActiveTechnician() {
        Ticket ticket = validTicket();

        ticket.assign(technician, manager);

        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
        assertEquals(technician, ticket.getAssignee());
    }

    @Test
    void technicianCannotAssignTicket() {
        Ticket ticket = validTicket();

        assertThrows(UnauthorizedActionException.class,
                () -> ticket.assign(technician, technician));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
        assertNull(ticket.getAssignee());
    }

    @Test
    void requesterCannotAssignTicket() {
        Ticket ticket = validTicket();
        User requester = new User("Requester", Role.REQUESTER);

        assertThrows(UnauthorizedActionException.class,
                () -> ticket.assign(technician, requester));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
        assertNull(ticket.getAssignee());
    }

    @Test
    void inactiveTechnicianCannotBeAssigned() {
        Ticket ticket = validTicket();
        User inactiveTechnician = new User("Former Tech", Role.TECHNICIAN, false);

        assertThrows(InvalidAssigneeException.class,
                () -> ticket.assign(inactiveTechnician, manager));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
        assertNull(ticket.getAssignee());
    }

    @Test
    void userWhoIsNotTechnicianCannotBeAssigned() {
        Ticket ticket = validTicket();
        User requester = new User("Requester", Role.REQUESTER);

        assertThrows(InvalidAssigneeException.class,
                () -> ticket.assign(requester, manager));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
        assertNull(ticket.getAssignee());
    }

    @Test
    void ticketThatIsNotNewCannotBeAssignedAgain() {
        Ticket ticket = validTicket();
        ticket.assign(technician, manager);
        User otherTechnician = new User("Other Tech", Role.TECHNICIAN);

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.assign(otherTechnician, manager));
        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
        assertEquals(technician, ticket.getAssignee());
    }
}
