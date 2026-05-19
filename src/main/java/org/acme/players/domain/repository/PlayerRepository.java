package org.acme.players.domain.repository;

import java.util.List;
import java.util.Optional;
import org.acme.players.domain.Player;
import org.acme.players.domain.valueobjects.PlayerId;

public interface PlayerRepository {
    Optional<Player> findById(PlayerId id);

    List<Player> findAll();

    void save(Player player);
}
