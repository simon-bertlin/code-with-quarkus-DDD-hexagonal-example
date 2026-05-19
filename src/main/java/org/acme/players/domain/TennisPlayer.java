package org.acme.players.domain;

import java.util.Objects;
import org.acme.players.domain.exceptions.TennisRankingTooLowException;
import org.acme.players.domain.valueobjects.AtpRanking;
import org.acme.players.domain.valueobjects.GrandSlamTitles;
import org.acme.players.domain.valueobjects.PlayerId;
import org.acme.players.domain.valueobjects.PlayerName;

public record TennisPlayer(
        PlayerId id,
        PlayerName name,
        AtpRanking ranking,
        GrandSlamTitles titles
) implements Player {
    private static final int MAIN_DRAW_CUTOFF = 100;

    public TennisPlayer {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(ranking);
        Objects.requireNonNull(titles);
    }

    @Override
    public Sport sport() {
        return Sport.TENNIS;
    }

    @Override
    public void assertEligibleToCompete() {
        if (ranking.value() > MAIN_DRAW_CUTOFF) {
            throw new TennisRankingTooLowException(id, ranking.value());
        }
    }
}
