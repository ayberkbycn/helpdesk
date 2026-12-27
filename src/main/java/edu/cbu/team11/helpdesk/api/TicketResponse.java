package edu.cbu.team11.helpdesk.api;

import edu.cbu.team11.helpdesk.domain.Category;
import edu.cbu.team11.helpdesk.domain.Priority;
import edu.cbu.team11.helpdesk.domain.Ticket;
import edu.cbu.team11.helpdesk.domain.TicketStatus;

import java.time.Clock;
import java.time.Instant;

public record TicketResponse(Long id, String title, Category category, String description, String location,
        TicketStatus status, Priority priority, String owner, String assignee, Instant createdAt,
        String resolutionNote, Instant resolvedAt, int reopenCount,
        Instant responseDeadline, Instant resolutionDeadline, boolean overdue, boolean escalated) {

    /** The clock decides whether the ticket is overdue or escalated at the moment of the request (SR-12, SR-17). */
    public static TicketResponse from(Ticket ticket, Clock clock) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getCategory(),
                ticket.getDescription(),
                ticket.getLocation(),
                ticket.getStatus(),
                ticket.getPriority(),
                ticket.getOwner() == null ? null : ticket.getOwner().name(),
                ticket.getAssignee() == null ? null : ticket.getAssignee().name(),
                ticket.getCreatedAt(),
                ticket.getResolutionNote(),
                ticket.getResolvedAt(),
                ticket.getReopenCount(),
                ticket.getResponseDeadline(),
                ticket.getResolutionDeadline(),
                ticket.isOverdue(clock),
                ticket.isEscalated(clock));
    }
}
