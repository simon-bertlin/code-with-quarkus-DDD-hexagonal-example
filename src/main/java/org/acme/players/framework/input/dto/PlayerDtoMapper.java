package org.acme.players.framework.input.dto;

import org.acme.players.domain.BasketballPlayer;
import org.acme.players.domain.GolfPlayer;
import org.acme.players.domain.Player;
import org.acme.players.domain.SoccerPlayer;
import org.acme.players.domain.TennisPlayer;

public final class PlayerDtoMapper {

    private PlayerDtoMapper() {
    }

    public static PlayerDto toDto(Player p) {
        return switch (p) {
            case SoccerPlayer s -> new SoccerPlayerDto(
                    s.id().value(), s.name().value(),
                    SoccerPlayerDto.fromDomain(s.position()),
                    s.goals().value());
            case BasketballPlayer b -> new BasketballPlayerDto(
                    b.id().value(), b.name().value(), b.number().value(), b.ppg().value());
            case TennisPlayer t -> new TennisPlayerDto(
                    t.id().value(), t.name().value(), t.ranking().value(), t.titles().value());
            case GolfPlayer g -> new GolfPlayerDto(
                    g.id().value(), g.name().value(), g.handicap().value(), g.tournamentsWon().value());
        };
    }
}
