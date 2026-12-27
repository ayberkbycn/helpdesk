package edu.cbu.team11.helpdesk.domain;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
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

    /** A clock that stands still at the given Europe/Istanbul local time, for example "2026-12-21T10:00". */
    static Clock clockAt(String localDateTime) {
        Instant instant = LocalDateTime.parse(localDateTime).atZone(ZoneId.of("Europe/Istanbul")).toInstant();
        return Clock.fixed(instant, ZoneOffset.UTC);
    }
}
