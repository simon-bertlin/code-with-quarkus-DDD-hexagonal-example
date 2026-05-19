package org.acme.players.domain.valueobjects;

public record GrandSlamTitles(int value) {
    public GrandSlamTitles {
        if (value < 0) throw new IllegalArgumentException("titles must be >= 0");
    }
}
