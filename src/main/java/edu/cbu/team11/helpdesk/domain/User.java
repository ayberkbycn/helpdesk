package edu.cbu.team11.helpdesk.domain;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public record User(String name, @Enumerated(EnumType.STRING) Role role, boolean active) {

    public User(String name, Role role) {
        this(name, role, true);
    }
}
