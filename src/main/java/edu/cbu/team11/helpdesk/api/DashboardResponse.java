package edu.cbu.team11.helpdesk.api;

import edu.cbu.team11.helpdesk.domain.Dashboard;

import java.util.Map;

/** Answer of GET /api/tickets/dashboard (US-12, SR-15). */
public record DashboardResponse(Map<String, Long> openTicketsPerTechnician, long overdueTickets,
        long escalatedTickets, long closedInLast7Days) {

    public static DashboardResponse from(Dashboard dashboard) {
        return new DashboardResponse(dashboard.openTicketsPerTechnician(), dashboard.overdueTickets(),
                dashboard.escalatedTickets(), dashboard.closedInLast7Days());
    }
}
