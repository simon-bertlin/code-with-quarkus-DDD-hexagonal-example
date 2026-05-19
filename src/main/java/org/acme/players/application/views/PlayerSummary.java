package org.acme.players.application.views;

public record PlayerSummary(
        String playerId,
        String playerName,
        String sport,
        String headlineStat
) {
}
