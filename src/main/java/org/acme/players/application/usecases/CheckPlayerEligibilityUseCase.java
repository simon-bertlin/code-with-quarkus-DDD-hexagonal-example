package org.acme.players.application.usecases;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.players.application.ports.CheckPlayerEligibility;
import org.acme.players.domain.Player;
import org.acme.players.domain.exceptions.PlayerNotFoundException;
import org.acme.players.domain.repository.PlayerRepository;
import org.acme.players.domain.valueobjects.PlayerId;

@ApplicationScoped
public class CheckPlayerEligibilityUseCase implements CheckPlayerEligibility {

    private final PlayerRepository repository;

    @Inject
    public CheckPlayerEligibilityUseCase(PlayerRepository repository) {
        this.repository = repository;
    }

    @Override
    public void execute(PlayerId id) {
        Player player = repository.findById(id)
                .orElseThrow(() -> new PlayerNotFoundException(id));
        player.assertEligibleToCompete();
    }
}
