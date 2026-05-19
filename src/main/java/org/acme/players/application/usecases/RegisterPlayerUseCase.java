package org.acme.players.application.usecases;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import org.acme.players.application.ports.RegisterPlayer;
import org.acme.players.domain.Player;
import org.acme.players.domain.repository.PlayerRepository;

@ApplicationScoped
public class RegisterPlayerUseCase implements RegisterPlayer {

    private final PlayerRepository repository;

    @Inject
    public RegisterPlayerUseCase(PlayerRepository repository) {
        this.repository = repository;
    }

    @Override
    public void execute(Player player) {
        Objects.requireNonNull(player);
        repository.save(player);
    }
}
