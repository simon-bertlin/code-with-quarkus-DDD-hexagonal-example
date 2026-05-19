package org.acme.players.domain.valueobjects;

public record GoalsScored(int value) {
    public GoalsScored {
        if (value < 0) throw new IllegalArgumentException("goals must be >= 0");
    }
}
