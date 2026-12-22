package edu.cbu.team11.helpdesk.api;

import edu.cbu.team11.helpdesk.application.TicketNotFoundException;
import edu.cbu.team11.helpdesk.application.UnknownCategoryException;
import edu.cbu.team11.helpdesk.application.UnknownUserException;
import edu.cbu.team11.helpdesk.domain.MissingFieldsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Turns rejected requests into HTTP status codes with a short JSON body. */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MissingFieldsException.class)
    public ResponseEntity<ErrorResponse> missingFields(MissingFieldsException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("MISSING_FIELDS", e.getMessage(), e.getMissingFields()));
    }

    @ExceptionHandler(UnknownCategoryException.class)
    public ResponseEntity<ErrorResponse> unknownCategory(UnknownCategoryException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("UNKNOWN_CATEGORY", e.getMessage()));
    }

    @ExceptionHandler(UnknownUserException.class)
    public ResponseEntity<ErrorResponse> unknownUser(UnknownUserException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("UNKNOWN_USER", e.getMessage()));
    }

    @ExceptionHandler(TicketNotFoundException.class)
    public ResponseEntity<ErrorResponse> ticketNotFound(TicketNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("TICKET_NOT_FOUND", e.getMessage()));
    }
}
