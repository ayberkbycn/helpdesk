package edu.cbu.team11.helpdesk.api;

import edu.cbu.team11.helpdesk.application.TicketService;
import edu.cbu.team11.helpdesk.domain.Ticket;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private static final String USER_HEADER = "X-User";

    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> create(
            @RequestHeader(value = USER_HEADER, required = false) String userName,
            @RequestBody CreateTicketRequest request) {
        Ticket ticket = service.create(userName, request.title(), request.category(),
                request.description(), request.location());
        return ResponseEntity.created(URI.create("/api/tickets/" + ticket.getId()))
                .body(TicketResponse.from(ticket));
    }

    @GetMapping("/{id}")
    public TicketResponse get(
            @RequestHeader(value = USER_HEADER, required = false) String userName,
            @PathVariable("id") Long id) {
        return TicketResponse.from(service.get(userName, id));
    }
}
