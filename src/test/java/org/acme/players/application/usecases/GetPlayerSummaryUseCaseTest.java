package org.acme.players.application.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.acme.players.application.PlayerSummaryAssembler;
import org.acme.players.application.views.PlayerSummary;
import org.acme.players.domain.BasketballPlayer;
import org.acme.players.domain.GolfPlayer;
import org.acme.players.domain.Player;
import org.acme.players.domain.SoccerPlayer;
import org.acme.players.domain.TennisPlayer;
import org.acme.players.domain.exceptions.PlayerNotFoundException;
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

class GetPlayerSummaryUseCaseTest {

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
        public void save(Player player) {
            store.put(player.id().value(), player);
        }
    }

    private static GetPlayerSummaryUseCase newUseCase(PlayerRepository repo) {
        return new GetPlayerSummaryUseCase(repo, new PlayerSummaryAssembler());
    }

    @Test
    void summarizesSoccerPlayer() {
        var repo = new FakePlayerRepository();
        repo.save(new SoccerPlayer(
                new PlayerId("1"), new PlayerName("Zlatan"),
                Position.FWD, new GoalsScored(573)));

        PlayerSummary out = newUseCase(repo).execute(new PlayerId("1"));

        assertEquals("Zlatan", out.playerName());
        assertEquals("soccer", out.sport());
        assertEquals("FWD, 573 goals", out.headlineStat());
    }

    @Test
    void summarizesBasketballPlayer() {
        var repo = new FakePlayerRepository();
        repo.save(new BasketballPlayer(
                new PlayerId("2"), new PlayerName("Jordan"),
                new JerseyNumber(23), new PointsPerGame(30.1)));

        PlayerSummary out = newUseCase(repo).execute(new PlayerId("2"));

        assertEquals("Jordan", out.playerName());
        assertEquals("basketball", out.sport());
        assertEquals("#23, 30.1 PPG", out.headlineStat());
    }

    @Test
    void summarizesTennisPlayer() {
        var repo = new FakePlayerRepository();
        repo.save(new TennisPlayer(
                new PlayerId("3"), new PlayerName("Djokovic"),
                new AtpRanking(1), new GrandSlamTitles(24)));

        PlayerSummary out = newUseCase(repo).execute(new PlayerId("3"));

        assertEquals("Djokovic", out.playerName());
        assertEquals("tennis", out.sport());
        assertEquals("ATP #1, 24 grand slams", out.headlineStat());
    }

    @Test
    void summarizesGolfPlayer() {
        var repo = new FakePlayerRepository();
        repo.save(new GolfPlayer(
                new PlayerId("4"), new PlayerName("Woods"),
                new Handicap(0.0), new TournamentsWon(82)));

        PlayerSummary out = newUseCase(repo).execute(new PlayerId("4"));

        assertEquals("Woods", out.playerName());
        assertEquals("golf", out.sport());
        assertEquals("handicap 0.0, 82 tournaments won", out.headlineStat());
    }

    @Test
    void throwsWhenPlayerMissing() {
        var useCase = newUseCase(new FakePlayerRepository());

        assertThrows(PlayerNotFoundException.class,
                () -> useCase.execute(new PlayerId("missing")));
    }
}
