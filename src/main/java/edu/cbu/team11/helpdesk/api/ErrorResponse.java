package edu.cbu.team11.helpdesk.api;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

public record ErrorResponse(String error, String message,
        @JsonInclude(JsonInclude.Include.NON_NULL) List<String> missingFields) {

    public ErrorResponse(String error, String message) {
        this(error, message, null);
    }
}
