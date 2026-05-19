package org.acme.players.domain.exceptions;

import org.acme.players.domain.valueobjects.PlayerId;

public final class SoccerNeverScoredException extends PlayerEligibilityException {

    public SoccerNeverScoredException(PlayerId playerId) {
        super(playerId, "Soccer player has never scored — not selected for the squad");
    }

    @Override
    public String code() {
        return "SOCCER_NEVER_SCORED";
    }
}
