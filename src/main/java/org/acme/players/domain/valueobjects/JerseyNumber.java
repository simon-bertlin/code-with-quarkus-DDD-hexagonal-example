package org.acme.players.domain.valueobjects;

public record JerseyNumber(int value) {
    public JerseyNumber {
        if (value < 0 || value > 99) throw new IllegalArgumentException("jersey must be 0-99");
    }
}
