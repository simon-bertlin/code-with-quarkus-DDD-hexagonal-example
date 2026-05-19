package org.acme.players.domain.valueobjects;

import java.util.Objects;

public record PlayerName(String value) {
    public PlayerName {
        Objects.requireNonNull(value, "name");
        if (value.isBlank()) throw new IllegalArgumentException("name must not be blank");
    }
}
