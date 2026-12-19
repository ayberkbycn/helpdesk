package edu.cbu.team11.helpdesk.domain;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

final class TicketFixtures {

    static final User REQUESTER = new User("Requester", Role.REQUESTER);
    static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-18T09:00:00Z"), ZoneOffset.UTC);

    private TicketFixtures() {
    }

    static Ticket newTicket() {
        return Ticket.create(REQUESTER, "Projector broken", Category.HARDWARE,
                "Projector does not turn on", "Building B, Room 204", CLOCK);
    }
}
