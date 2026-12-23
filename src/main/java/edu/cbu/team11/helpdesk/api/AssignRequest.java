package edu.cbu.team11.helpdesk.api;

/** Body of POST /api/tickets/{id}/assign. The technician is named by user name, for example tech1. */
public record AssignRequest(String technician) {
}
