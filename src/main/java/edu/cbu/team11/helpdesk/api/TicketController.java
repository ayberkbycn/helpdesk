package edu.cbu.team11.helpdesk.api;

import edu.cbu.team11.helpdesk.application.TicketService;
import edu.cbu.team11.helpdesk.domain.Ticket;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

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

    @GetMapping
    public List<TicketResponse> list(
            @RequestHeader(value = USER_HEADER, required = false) String userName) {
        return service.list(userName).stream().map(TicketResponse::from).toList();
    }

    @GetMapping("/{id}")
    public TicketResponse get(
            @RequestHeader(value = USER_HEADER, required = false) String userName,
            @PathVariable("id") Long id) {
        return TicketResponse.from(service.get(userName, id));
    }

    @PutMapping("/{id}/priority")
    public TicketResponse setPriority(
            @RequestHeader(value = USER_HEADER, required = false) String userName,
            @PathVariable("id") Long id,
            @RequestBody SetPriorityRequest request) {
        return TicketResponse.from(service.setPriority(userName, id, request.priority()));
    }

    @PostMapping("/{id}/assign")
    public TicketResponse assign(
            @RequestHeader(value = USER_HEADER, required = false) String userName,
            @PathVariable("id") Long id,
            @RequestBody AssignRequest request) {
        return TicketResponse.from(service.assign(userName, id, request.technician()));
    }

    @PostMapping("/{id}/start")
    public TicketResponse startWork(
            @RequestHeader(value = USER_HEADER, required = false) String userName,
            @PathVariable("id") Long id) {
        return TicketResponse.from(service.startWork(userName, id));
    }

    @PostMapping("/{id}/resolve")
    public TicketResponse resolve(
            @RequestHeader(value = USER_HEADER, required = false) String userName,
            @PathVariable("id") Long id,
            @RequestBody ResolveRequest request) {
        return TicketResponse.from(service.resolve(userName, id, request.note()));
    }

    @PostMapping("/{id}/cancel")
    public TicketResponse cancel(
            @RequestHeader(value = USER_HEADER, required = false) String userName,
            @PathVariable("id") Long id) {
        return TicketResponse.from(service.cancel(userName, id));
    }

    @PostMapping("/{id}/confirm")
    public TicketResponse confirm(
            @RequestHeader(value = USER_HEADER, required = false) String userName,
            @PathVariable("id") Long id) {
        return TicketResponse.from(service.confirm(userName, id));
    }

    @PostMapping("/{id}/reopen")
    public TicketResponse reopen(
            @RequestHeader(value = USER_HEADER, required = false) String userName,
            @PathVariable("id") Long id) {
        return TicketResponse.from(service.reopen(userName, id));
    }
}
