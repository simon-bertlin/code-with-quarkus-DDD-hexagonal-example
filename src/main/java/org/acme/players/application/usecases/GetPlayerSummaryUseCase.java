package org.acme.players.application.usecases;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.players.application.PlayerSummaryAssembler;
import org.acme.players.application.ports.GetPlayerSummary;
import org.acme.players.application.views.PlayerSummary;
import org.acme.players.domain.exceptions.PlayerNotFoundException;
import org.acme.players.domain.repository.PlayerRepository;
import org.acme.players.domain.valueobjects.PlayerId;

@ApplicationScoped
public class GetPlayerSummaryUseCase implements GetPlayerSummary {

    private final PlayerRepository repository;
    private final PlayerSummaryAssembler assembler;

    @Inject
    public GetPlayerSummaryUseCase(PlayerRepository repository, PlayerSummaryAssembler assembler) {
        this.repository = repository;
        this.assembler = assembler;
    }

    @Override
    public PlayerSummary execute(PlayerId id) {
        return assembler.assemble(
                repository.findById(id)
                        .orElseThrow(() -> new PlayerNotFoundException(id)));
    }
}
