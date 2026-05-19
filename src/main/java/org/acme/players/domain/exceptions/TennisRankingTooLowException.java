package org.acme.players.domain.exceptions;

import java.util.Locale;
import org.acme.players.domain.valueobjects.PlayerId;

public final class TennisRankingTooLowException extends PlayerEligibilityException {

    public TennisRankingTooLowException(PlayerId playerId, int ranking) {
        super(playerId, String.format(Locale.ROOT,
                "Tennis player is ATP #%d — outside the main draw cutoff", ranking));
    }

    @Override
    public String code() {
        return "TENNIS_RANKING_TOO_LOW";
    }
}
