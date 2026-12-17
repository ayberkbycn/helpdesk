package edu.cbu.team11.helpdesk.domain;

import java.util.List;

public class MissingFieldsException extends RuntimeException {

    public List<String> getMissingFields() {
        return List.of();
    }
}