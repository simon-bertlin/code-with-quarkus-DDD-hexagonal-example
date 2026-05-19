package org.acme.players.application.usecases;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.acme.players.domain.BasketballPlayer;
import org.acme.players.domain.GolfPlayer;
import org.acme.players.domain.Player;
import org.acme.players.domain.SoccerPlayer;
import org.acme.players.domain.TennisPlayer;
import org.acme.players.domain.exceptions.BasketballBenchedException;
import org.acme.players.domain.exceptions.GolfHandicapTooHighException;
import org.acme.players.domain.exceptions.PlayerNotFoundException;
import org.acme.players.domain.exceptions.SoccerNeverScoredException;
import org.acme.players.domain.exceptions.TennisRankingTooLowException;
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
import org.junit.jupiter.api.Test;

class CheckPlayerEligibilityUseCaseTest {

    private static class FakePlayerRepository implements PlayerRepository {
        private final Map<String, Player> store = new ConcurrentHashMap<>();

        @Override
        public Optional<Player> findById(PlayerId id) {
            return Optional.ofNullable(store.get(id.value()));
        }

        @Override
        public List<Player> findAll() {
            return new ArrayList<>(store.values());
        }

        @Override
        public void save(Player p) {
            store.put(p.id().value(), p);
        }
    }

    private CheckPlayerEligibilityUseCase useCaseWith(Player p) {
        var repo = new FakePlayerRepository();
        repo.save(p);
        return new CheckPlayerEligibilityUseCase(repo);
    }

    @Test
    void eligibleSoccerPasses() {
        var p = new SoccerPlayer(new PlayerId("1"), new PlayerName("Zlatan"),
                Position.FWD, new GoalsScored(573));
        assertDoesNotThrow(() -> useCaseWith(p).execute(new PlayerId("1")));
    }

    @Test
    void soccerWithZeroGoalsThrowsItsOwnException() {
        var p = new SoccerPlayer(new PlayerId("5"), new PlayerName("Rookie"),
                Position.FWD, new GoalsScored(0));
        var ex = assertThrows(SoccerNeverScoredException.class,
                () -> useCaseWith(p).execute(new PlayerId("5")));
        assertEquals("SOCCER_NEVER_SCORED", ex.code());
        assertEquals("5", ex.playerId().value());
    }

    @Test
    void eligibleBasketballPasses() {
        var p = new BasketballPlayer(new PlayerId("2"), new PlayerName("Jordan"),
                new JerseyNumber(23), new PointsPerGame(30.1));
        assertDoesNotThrow(() -> useCaseWith(p).execute(new PlayerId("2")));
    }

    @Test
    void lowPpgBasketballThrowsItsOwnException() {
        var p = new BasketballPlayer(new PlayerId("6"), new PlayerName("Bench"),
                new JerseyNumber(99), new PointsPerGame(2.0));
        var ex = assertThrows(BasketballBenchedException.class,
                () -> useCaseWith(p).execute(new PlayerId("6")));
        assertEquals("BASKETBALL_BENCHED", ex.code());
    }

    @Test
    void eligibleTennisPasses() {
        var p = new TennisPlayer(new PlayerId("3"), new PlayerName("Djokovic"),
                new AtpRanking(1), new GrandSlamTitles(24));
        assertDoesNotThrow(() -> useCaseWith(p).execute(new PlayerId("3")));
    }

    @Test
    void lowRankingTennisThrowsItsOwnException() {
        var p = new TennisPlayer(new PlayerId("7"), new PlayerName("Qualifier"),
                new AtpRanking(250), new GrandSlamTitles(0));
        var ex = assertThrows(TennisRankingTooLowException.class,
                () -> useCaseWith(p).execute(new PlayerId("7")));
        assertEquals("TENNIS_RANKING_TOO_LOW", ex.code());
    }

    @Test
    void eligibleGolfPasses() {
        var p = new GolfPlayer(new PlayerId("4"), new PlayerName("Woods"),
                new Handicap(0.0), new TournamentsWon(82));
        assertDoesNotThrow(() -> useCaseWith(p).execute(new PlayerId("4")));
    }

    @Test
    void highHandicapGolfThrowsItsOwnException() {
        var p = new GolfPlayer(new PlayerId("8"), new PlayerName("Weekend"),
                new Handicap(32.0), new TournamentsWon(0));
        var ex = assertThrows(GolfHandicapTooHighException.class,
                () -> useCaseWith(p).execute(new PlayerId("8")));
        assertEquals("GOLF_HANDICAP_TOO_HIGH", ex.code());
    }

    @Test
    void missingPlayerThrowsNotFound() {
        var repo = new FakePlayerRepository();
        var useCase = new CheckPlayerEligibilityUseCase(repo);
        assertThrows(PlayerNotFoundException.class,
                () -> useCase.execute(new PlayerId("missing")));
    }
}
