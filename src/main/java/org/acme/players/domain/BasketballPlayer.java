package org.acme.players.domain;

import java.util.Objects;
import org.acme.players.domain.exceptions.BasketballBenchedException;
import org.acme.players.domain.valueobjects.JerseyNumber;
import org.acme.players.domain.valueobjects.PlayerId;
import org.acme.players.domain.valueobjects.PlayerName;
import org.acme.players.domain.valueobjects.PointsPerGame;

public record BasketballPlayer(
        PlayerId id,
        PlayerName name,
        JerseyNumber number,
        PointsPerGame ppg
) implements Player {
    private static final double MIN_PPG_TO_START = 5.0;

    public BasketballPlayer {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(number);
        Objects.requireNonNull(ppg);
    }

    @Override
    public Sport sport() {
        return Sport.BASKETBALL;
    }

    @Override
    public void assertEligibleToCompete() {
        if (ppg.value() < MIN_PPG_TO_START) {
            throw new BasketballBenchedException(id, ppg.value());
        }
    }
}
