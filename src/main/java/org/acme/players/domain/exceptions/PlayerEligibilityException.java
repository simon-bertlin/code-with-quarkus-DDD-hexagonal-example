package org.acme.players.domain.exceptions;

import java.util.Objects;
import org.acme.players.domain.valueobjects.PlayerId;

public sealed abstract class PlayerEligibilityException extends RuntimeException
        permits SoccerNeverScoredException,
                BasketballBenchedException,
                TennisRankingTooLowException,
                GolfHandicapTooHighException {

    private final PlayerId playerId;

    protected PlayerEligibilityException(PlayerId playerId, String message) {
        super(message);
        this.playerId = Objects.requireNonNull(playerId);
    }

    public final PlayerId playerId() {
        return playerId;
    }

    public abstract String code();
}
