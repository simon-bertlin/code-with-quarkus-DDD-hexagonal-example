package org.acme.players.domain.valueobjects;

public record Handicap(double value) {
    public Handicap {
        if (value < -10 || value > 54) throw new IllegalArgumentException("handicap must be -10..54");
    }
}
