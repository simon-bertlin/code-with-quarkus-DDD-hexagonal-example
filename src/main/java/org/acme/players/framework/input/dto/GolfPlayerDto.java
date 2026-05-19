package org.acme.players.framework.input.dto;

import org.acme.players.domain.GolfPlayer;
import org.acme.players.domain.valueobjects.Handicap;
import org.acme.players.domain.valueobjects.PlayerId;
import org.acme.players.domain.valueobjects.PlayerName;
import org.acme.players.domain.valueobjects.TournamentsWon;

public record GolfPlayerDto(String id, String name, double handicap, int tournamentsWon)
        implements PlayerDto {

    @Override
    public GolfPlayer toDomain() {
        return new GolfPlayer(
                new PlayerId(id),
                new PlayerName(name),
                new Handicap(handicap),
                new TournamentsWon(tournamentsWon));
    }
}
