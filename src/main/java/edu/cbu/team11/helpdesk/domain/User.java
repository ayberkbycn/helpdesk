package edu.cbu.team11.helpdesk.domain;

public record User(String name, Role role, boolean active) {

    public User(String name, Role role) {
        this(name, role, true);
    }
}
