package org.acme.players.domain.exceptions;

import java.util.Objects;
import org.acme.players.domain.valueobjects.PlayerId;

public class PlayerNotFoundException extends RuntimeException {

    private final PlayerId playerId;

    public PlayerNotFoundException(PlayerId playerId) {
        super("Player not found: " + Objects.requireNonNull(playerId).value());
        this.playerId = playerId;
    }

    public PlayerId playerId() {
        return playerId;
    }
}
