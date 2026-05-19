package org.acme.players.domain.valueobjects;

import java.util.Objects;

public record PlayerId(String value) {
    public PlayerId {
        Objects.requireNonNull(value, "id");
        if (value.isBlank()) throw new IllegalArgumentException("id must not be blank");
    }
}
