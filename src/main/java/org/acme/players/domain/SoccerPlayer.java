package org.acme.players.domain;

import java.util.Objects;
import org.acme.players.domain.exceptions.SoccerNeverScoredException;
import org.acme.players.domain.valueobjects.GoalsScored;
import org.acme.players.domain.valueobjects.PlayerId;
import org.acme.players.domain.valueobjects.PlayerName;
import org.acme.players.domain.valueobjects.Position;

public record SoccerPlayer(
        PlayerId id,
        PlayerName name,
        Position position,
        GoalsScored goals
) implements Player {
    public SoccerPlayer {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(position);
        Objects.requireNonNull(goals);
    }

    @Override
    public Sport sport() {
        return Sport.SOCCER;
    }

    @Override
    public void assertEligibleToCompete() {
        if (goals.value() == 0) {
            throw new SoccerNeverScoredException(id);
        }
    }
}
