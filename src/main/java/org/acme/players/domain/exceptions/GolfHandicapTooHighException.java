package org.acme.players.domain.exceptions;

import java.util.Locale;
import org.acme.players.domain.valueobjects.PlayerId;

public final class GolfHandicapTooHighException extends PlayerEligibilityException {

    public GolfHandicapTooHighException(PlayerId playerId, double handicap) {
        super(playerId, String.format(Locale.ROOT,
                "Golf player handicap %.1f is above the tournament cutoff", handicap));
    }

    @Override
    public String code() {
        return "GOLF_HANDICAP_TOO_HIGH";
    }
}
