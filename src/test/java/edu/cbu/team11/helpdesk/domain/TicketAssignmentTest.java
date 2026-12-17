package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
