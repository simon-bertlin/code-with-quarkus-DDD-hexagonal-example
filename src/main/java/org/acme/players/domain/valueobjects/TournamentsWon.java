package org.acme.players.domain.valueobjects;

public record TournamentsWon(int value) {
    public TournamentsWon {
        if (value < 0) throw new IllegalArgumentException("tournamentsWon must be >= 0");
    }
}
