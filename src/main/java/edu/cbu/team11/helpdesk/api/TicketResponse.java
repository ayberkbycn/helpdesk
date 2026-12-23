package edu.cbu.team11.helpdesk.api;

import edu.cbu.team11.helpdesk.domain.Category;
import edu.cbu.team11.helpdesk.domain.Priority;
import edu.cbu.team11.helpdesk.domain.Ticket;
import edu.cbu.team11.helpdesk.domain.TicketStatus;

import java.time.Instant;

public record TicketResponse(Long id, String title, Category category, String description, String location,
        TicketStatus status, Priority priority, String owner, String assignee, Instant createdAt,
        String resolutionNote, Instant resolvedAt, int reopenCount) {

    public static TicketResponse from(Ticket ticket) {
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
                ticket.getReopenCount());
    }
}
