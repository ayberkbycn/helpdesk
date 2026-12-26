package edu.cbu.team11.helpdesk.persistence;

import edu.cbu.team11.helpdesk.domain.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByOwnerNameOrderByIdAsc(String ownerName);

    List<Ticket> findAllByOrderByIdAsc();
}
