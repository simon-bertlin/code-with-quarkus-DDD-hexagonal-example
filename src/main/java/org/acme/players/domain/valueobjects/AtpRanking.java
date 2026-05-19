package org.acme.players.domain.valueobjects;

public record AtpRanking(int value) {
    public AtpRanking {
        if (value < 1) throw new IllegalArgumentException("ranking must be >= 1");
    }
}
