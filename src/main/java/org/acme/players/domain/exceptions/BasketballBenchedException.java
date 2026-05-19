package org.acme.players.domain.exceptions;

import java.util.Locale;
import org.acme.players.domain.valueobjects.PlayerId;

public final class BasketballBenchedException extends PlayerEligibilityException {

    public BasketballBenchedException(PlayerId playerId, double ppg) {
        super(playerId, String.format(Locale.ROOT,
                "Basketball player averages only %.1f PPG — riding the bench", ppg));
    }

    @Override
    public String code() {
        return "BASKETBALL_BENCHED";
    }
}
