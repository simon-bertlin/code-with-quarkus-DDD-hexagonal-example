package org.acme.players.framework.input.dto;

import org.acme.players.domain.BasketballPlayer;
import org.acme.players.domain.valueobjects.JerseyNumber;
import org.acme.players.domain.valueobjects.PlayerId;
import org.acme.players.domain.valueobjects.PlayerName;
import org.acme.players.domain.valueobjects.PointsPerGame;

public record BasketballPlayerDto(String id, String name, int jerseyNumber, double ppg)
        implements PlayerDto {

    @Override
    public BasketballPlayer toDomain() {
        return new BasketballPlayer(
                new PlayerId(id),
                new PlayerName(name),
                new JerseyNumber(jerseyNumber),
                new PointsPerGame(ppg));
    }
}
