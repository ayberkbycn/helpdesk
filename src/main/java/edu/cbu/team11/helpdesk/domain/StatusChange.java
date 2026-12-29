package edu.cbu.team11.helpdesk.domain;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.Instant;

/**
 * HD-17 / SR-16 (US-14): one status change of a ticket. {@code fromStatus} is empty for the creation of the ticket;
 * {@code changedBy} is the name of the user, or {@code system} for the automatic close (SR-13).
 */
@Embeddable
public record StatusChange(@Enumerated(EnumType.STRING) TicketStatus fromStatus,
        @Enumerated(EnumType.STRING) TicketStatus toStatus, String changedBy, Instant changedAt) {
}
