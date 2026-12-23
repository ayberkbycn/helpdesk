package edu.cbu.team11.helpdesk.api;

import edu.cbu.team11.helpdesk.application.TicketNotFoundException;
import edu.cbu.team11.helpdesk.application.UnknownCategoryException;
import edu.cbu.team11.helpdesk.application.UnknownPriorityException;
import edu.cbu.team11.helpdesk.application.UnknownUserException;
import edu.cbu.team11.helpdesk.domain.InvalidAssigneeException;
import edu.cbu.team11.helpdesk.domain.InvalidStatusTransitionException;
import edu.cbu.team11.helpdesk.domain.MissingFieldsException;
import edu.cbu.team11.helpdesk.domain.ReopenLimitReachedException;
import edu.cbu.team11.helpdesk.domain.UnauthorizedActionException;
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

    @ExceptionHandler(UnknownPriorityException.class)
    public ResponseEntity<ErrorResponse> unknownPriority(UnknownPriorityException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("UNKNOWN_PRIORITY", e.getMessage()));
    }

    @ExceptionHandler(InvalidAssigneeException.class)
    public ResponseEntity<ErrorResponse> invalidAssignee(InvalidAssigneeException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("INVALID_ASSIGNEE", "The assignee must be an active technician"));
    }

    @ExceptionHandler(UnknownUserException.class)
    public ResponseEntity<ErrorResponse> unknownUser(UnknownUserException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("UNKNOWN_USER", e.getMessage()));
    }

    @ExceptionHandler(UnauthorizedActionException.class)
    public ResponseEntity<ErrorResponse> forbidden(UnauthorizedActionException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErrorResponse("FORBIDDEN", "This user is not allowed to perform this action"));
    }

    @ExceptionHandler(TicketNotFoundException.class)
    public ResponseEntity<ErrorResponse> ticketNotFound(TicketNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("TICKET_NOT_FOUND", e.getMessage()));
    }

    @ExceptionHandler(ReopenLimitReachedException.class)
    public ResponseEntity<ErrorResponse> reopenLimitReached(ReopenLimitReachedException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("REOPEN_LIMIT_REACHED", e.getMessage()));
    }

    @ExceptionHandler(InvalidStatusTransitionException.class)
    public ResponseEntity<ErrorResponse> invalidStatusTransition(InvalidStatusTransitionException e) {
        String message = e.getMessage() != null ? e.getMessage()
                : "The ticket is not in a status that allows this action";
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("INVALID_STATUS_TRANSITION", message));
    }
}
