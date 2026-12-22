package edu.cbu.team11.helpdesk.api;

/** Body of POST /api/tickets. Other properties, for example a priority, are ignored (US-01 criterion 4). */
public record CreateTicketRequest(String title, String category, String description, String location) {
}
