package edu.cbu.team11.helpdesk.api;

/** Body of POST /api/tickets/{id}/resolve. */
public record ResolveRequest(String note) {
}
