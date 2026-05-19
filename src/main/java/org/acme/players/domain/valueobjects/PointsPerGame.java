package org.acme.players.domain.valueobjects;

public record PointsPerGame(double value) {
    public PointsPerGame {
        if (value < 0) throw new IllegalArgumentException("ppg must be >= 0");
    }
}
