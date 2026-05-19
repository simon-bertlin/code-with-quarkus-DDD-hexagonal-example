package org.acme.players.framework.output.persistence;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.acme.players.domain.BasketballPlayer;
import org.acme.players.domain.GolfPlayer;
import org.acme.players.domain.SoccerPlayer;
import org.acme.players.domain.TennisPlayer;
import org.acme.players.domain.repository.PlayerRepository;
import org.acme.players.domain.valueobjects.AtpRanking;
import org.acme.players.domain.valueobjects.GoalsScored;
import org.acme.players.domain.valueobjects.GrandSlamTitles;
import org.acme.players.domain.valueobjects.Handicap;
import org.acme.players.domain.valueobjects.JerseyNumber;
import org.acme.players.domain.valueobjects.PlayerId;
import org.acme.players.domain.valueobjects.PlayerName;
import org.acme.players.domain.valueobjects.PointsPerGame;
import org.acme.players.domain.valueobjects.Position;
import org.acme.players.domain.valueobjects.TournamentsWon;

@ApplicationScoped
public class InMemoryPlayerSeeder {

    void onStart(@Observes StartupEvent event, PlayerRepository repository) {
        repository.save(new SoccerPlayer(
                new PlayerId("1"),
                new PlayerName("Zlatan"),
                Position.FWD,
                new GoalsScored(573)));
        repository.save(new BasketballPlayer(
                new PlayerId("2"),
                new PlayerName("Jordan"),
                new JerseyNumber(23),
                new PointsPerGame(30.1)));
        repository.save(new TennisPlayer(
                new PlayerId("3"),
                new PlayerName("Djokovic"),
                new AtpRanking(1),
                new GrandSlamTitles(24)));
        repository.save(new GolfPlayer(
                new PlayerId("4"),
                new PlayerName("Woods"),
                new Handicap(0.0),
                new TournamentsWon(82)));

        // Ineligible counterparts — each one trips its own exception subtype
        repository.save(new SoccerPlayer(
                new PlayerId("5"),
                new PlayerName("Goalless Greg"),
                Position.FWD,
                new GoalsScored(0)));
        repository.save(new BasketballPlayer(
                new PlayerId("6"),
                new PlayerName("Benchwarmer Bob"),
                new JerseyNumber(99),
                new PointsPerGame(2.4)));
        repository.save(new TennisPlayer(
                new PlayerId("7"),
                new PlayerName("Qualifier Quentin"),
                new AtpRanking(250),
                new GrandSlamTitles(0)));
        repository.save(new GolfPlayer(
                new PlayerId("8"),
                new PlayerName("Weekend Warrior"),
                new Handicap(32.0),
                new TournamentsWon(0)));
    }
}
