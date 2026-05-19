package org.acme.players.application.usecases;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import org.acme.players.application.ports.ListPlayers;
import org.acme.players.domain.Player;
import org.acme.players.domain.repository.PlayerRepository;

@ApplicationScoped
public class ListPlayersUseCase implements ListPlayers {

    private final PlayerRepository repository;

    @Inject
    public ListPlayersUseCase(PlayerRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Player> execute() {
        return repository.findAll();
    }
}
