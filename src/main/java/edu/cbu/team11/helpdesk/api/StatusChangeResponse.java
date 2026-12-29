package edu.cbu.team11.helpdesk.api;

import edu.cbu.team11.helpdesk.domain.StatusChange;
import edu.cbu.team11.helpdesk.domain.TicketStatus;

import java.time.Instant;

/** One entry of GET /api/tickets/{id}/history (US-14, SR-16). {@code fromStatus} is null for the creation. */
public record StatusChangeResponse(TicketStatus fromStatus, TicketStatus toStatus, String changedBy,
        Instant changedAt) {

    public static StatusChangeResponse from(StatusChange change) {
        return new StatusChangeResponse(change.fromStatus(), change.toStatus(), change.changedBy(),
                change.changedAt());
    }
}
