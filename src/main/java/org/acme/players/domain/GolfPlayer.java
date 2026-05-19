package org.acme.players.domain;

import java.util.Objects;
import org.acme.players.domain.exceptions.GolfHandicapTooHighException;
import org.acme.players.domain.valueobjects.Handicap;
import org.acme.players.domain.valueobjects.PlayerId;
import org.acme.players.domain.valueobjects.PlayerName;
import org.acme.players.domain.valueobjects.TournamentsWon;

public record GolfPlayer(
        PlayerId id,
        PlayerName name,
        Handicap handicap,
        TournamentsWon tournamentsWon
) implements Player {
    private static final double TOURNAMENT_HANDICAP_CUTOFF = 28.0;

    public GolfPlayer {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(handicap);
        Objects.requireNonNull(tournamentsWon);
    }

    @Override
    public Sport sport() {
        return Sport.GOLF;
    }

    @Override
    public void assertEligibleToCompete() {
        if (handicap.value() > TOURNAMENT_HANDICAP_CUTOFF) {
            throw new GolfHandicapTooHighException(id, handicap.value());
        }
    }
}
