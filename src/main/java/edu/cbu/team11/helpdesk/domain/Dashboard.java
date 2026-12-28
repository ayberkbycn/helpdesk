package edu.cbu.team11.helpdesk.domain;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * HD-14 / SR-15 (US-12): the manager's dashboard. Calculated from the tickets and the clock at the time of the
 * request; nothing of it is stored.
 *
 * @param openTicketsPerTechnician number of Assigned, In Progress and Reopened tickets per technician name
 * @param overdueTickets           number of overdue tickets (SR-12)
 * @param escalatedTickets         number of escalated tickets (SR-17, CHG-01)
 * @param closedInLast7Days        number of tickets closed in the 7 days before the request
 */
public record Dashboard(Map<String, Long> openTicketsPerTechnician, long overdueTickets, long escalatedTickets,
        long closedInLast7Days) {

    public static Dashboard of(List<Ticket> tickets, Clock clock) {
        Map<String, Long> openPerTechnician = tickets.stream()
                .filter(Dashboard::isOpen)
                .collect(Collectors.groupingBy(ticket -> ticket.getAssignee().name(), TreeMap::new,
                        Collectors.counting()));
        return new Dashboard(openPerTechnician, 0, 0, 0);
    }

    private static boolean isOpen(Ticket ticket) {
        TicketStatus status = ticket.getStatus();
        return status == TicketStatus.ASSIGNED || status == TicketStatus.IN_PROGRESS || status == TicketStatus.REOPENED;
    }
}
