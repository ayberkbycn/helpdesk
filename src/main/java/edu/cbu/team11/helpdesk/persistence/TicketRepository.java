package edu.cbu.team11.helpdesk.persistence;

import edu.cbu.team11.helpdesk.domain.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
}
