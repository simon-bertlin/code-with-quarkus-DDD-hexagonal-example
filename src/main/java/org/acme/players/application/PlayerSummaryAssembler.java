package org.acme.players.application;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.Locale;
import org.acme.players.application.views.PlayerSummary;
import org.acme.players.domain.BasketballPlayer;
import org.acme.players.domain.GolfPlayer;
import org.acme.players.domain.Player;
import org.acme.players.domain.SoccerPlayer;
import org.acme.players.domain.Sport;
import org.acme.players.domain.TennisPlayer;
import org.acme.players.domain.valueobjects.Position;

@ApplicationScoped
public class PlayerSummaryAssembler {

    public PlayerSummary assemble(Player player) {
        String headlineStat = switch (player) {
            case SoccerPlayer s -> String.format(Locale.ROOT, "%s, %d goals",
                    displayPosition(s.position()), s.goals().value());
            case BasketballPlayer b -> String.format(Locale.ROOT, "#%d, %.1f PPG",
                    b.number().value(), b.ppg().value());
            case TennisPlayer t -> String.format(Locale.ROOT, "ATP #%d, %d grand slams",
                    t.ranking().value(), t.titles().value());
            case GolfPlayer g -> String.format(Locale.ROOT, "handicap %.1f, %d tournaments won",
                    g.handicap().value(), g.tournamentsWon().value());
        };
        return new PlayerSummary(
                player.id().value(),
                player.name().value(),
                displaySport(player.sport()),
                headlineStat);
    }

    private static String displaySport(Sport sport) {
        return switch (sport) {
            case SOCCER -> "soccer";
            case BASKETBALL -> "basketball";
            case TENNIS -> "tennis";
            case GOLF -> "golf";
        };
    }

    private static String displayPosition(Position position) {
        return switch (position) {
            case GK -> "GK";
            case DEF -> "DEF";
            case MID -> "MID";
            case FWD -> "FWD";
        };
    }
}
