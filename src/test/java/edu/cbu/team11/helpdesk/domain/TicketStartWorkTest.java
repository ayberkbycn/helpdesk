package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
